package com.fugs.eat.service.impl;

import com.fugs.eat.common.constant.SpotConstants;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.entity.FoodSpot;
import com.fugs.eat.mapper.FoodSpotImageMapper;
import com.fugs.eat.mapper.FoodSpotMapper;
import com.fugs.eat.mapper.FoodSpotVoteMapper;
import com.fugs.eat.service.AdminSpotService;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.service.UserNoticeService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.SpotVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 宝藏投稿后台服务：分页审核、状态流转、重复投稿合并。
 * <p>
 * 状态机：0 待审核 → 1 已发布 / 2 已驳回；1 已发布 → 4 已下线；0/1 → 3 已合并。
 * 状态更新使用“fromStatus 条件更新”（CAS 式），返回 0 表示已被他人处理，需提示刷新。
 * <p>
 * 依赖表：food_spot、food_spot_image、food_spot_vote；同时写操作日志，并通过
 * {@link UserNoticeService} 向投稿人发旁路站内信（通知失败不影响主事务）。
 */
@Service
public class AdminSpotServiceImpl implements AdminSpotService {

    private static final Logger log = LoggerFactory.getLogger(AdminSpotServiceImpl.class);

    @Autowired
    private FoodSpotMapper spotMapper;

    @Autowired
    private FoodSpotImageMapper imageMapper;

    @Autowired
    private FoodSpotVoteMapper voteMapper;

    @Autowired
    private UserNoticeService userNoticeService;

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 后台分页列表；status 为空时查全部。待审核（0）的记录会附带最多 3 条相似宝藏，
     * 供审核人判断是否重复投稿，相似项需剔除自身。
     */
    @Override
    public PageResult<SpotVO> list(Integer status, int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 20);
        PageHelper.startPage(safePageNum, safePageSize);
        List<SpotVO> rows = spotMapper.selectAdminPage(status);
        PageInfo<SpotVO> pageInfo = new PageInfo<>(rows);
        for (SpotVO row : rows) {
            decorate(row);
            if (row.getStatus() != null && row.getStatus() == 0) {
                List<SpotVO> similar = spotMapper.selectSimilar(row.getName(), 3);
                similar.removeIf(item -> item.getId().equals(row.getId()));
                for (SpotVO item : similar) {
                    decorate(item);
                }
                row.setSimilar(similar);
            }
        }
        return PageResult.of(pageInfo.getTotal(), safePageNum, safePageSize, rows);
    }

    /**
     * 审核处理。action：approve 通过（0→1）、reject 驳回（0→2，需 2~200 字原因）、
     * offline 下线（1→4）。仅允许从待审/已发布流转，条件更新失败视为状态已变化。
     * 副作用：更新 food_spot、写操作日志、向投稿人发站内信（approve/reject 时）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(Long id, String action, String rejectReason,
                       LoginUserVO operator, String ip) {
        FoodSpot spot = spotMapper.selectById(id);
        if (spot == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "投稿不存在");
        }
        Long handlerId = operator == null ? null : operator.getId();
        int updated;
        if ("approve".equals(action)) {
            // 仅当仍为待审核(0)时才更新，避免并发覆盖他人处理结果
            updated = spotMapper.updateStatus(id, 0, 1, null, handlerId);
            if (updated > 0) {
                notify(spot, "宝藏投稿已通过",
                        "你投稿的「" + spot.getName() + "」已发布，感谢分享。");
            }
        } else if ("reject".equals(action)) {
            String reason = rejectReason == null ? "" : rejectReason.trim();
            if (reason.length() < 2 || reason.length() > 200) {
                throw new BusinessException("请填写 2~200 字的驳回原因");
            }
            updated = spotMapper.updateStatus(id, 0, 2, reason, handlerId);
            if (updated > 0) {
                notify(spot, "宝藏投稿未通过",
                        "你投稿的「" + spot.getName() + "」未通过：\n" + reason);
            }
        } else if ("offline".equals(action)) {
            // 下线只允许从已发布(1)进入
            updated = spotMapper.updateStatus(id, 1, 4, null, handlerId);
        } else {
            throw new BusinessException("处理动作不合法");
        }

        if (updated == 0) {
            throw new BusinessException("该投稿状态已变化，请刷新后重试");
        }
        operationLogService.record("spot", action, id,
                "宝藏#" + id + "「" + spot.getName() + "」 -> "
                        + SpotConstants.statusDesc(targetStatus(action)),
                operator, ip);
    }

    /**
     * 将重复投稿合并到目标宝藏。
     * <p>
     * 约束：目标必须已发布(1)；来源只能是待审(0)或已发布(1)；不能合并到自身。
     * 副作用：迁移图片与投票到目标、把来源的想/去过计数累加到目标、
     * 来源置为已合并(3)并清空其图片与投票，最后写日志并通知来源投稿人。
     * 全部在同一事务内，任一步失败整体回滚。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merge(Long id, Long targetId, LoginUserVO operator, String ip) {
        if (targetId == null || targetId.equals(id)) {
            throw new BusinessException("请选择要合并到的目标宝藏");
        }
        FoodSpot source = spotMapper.selectById(id);
        FoodSpot target = spotMapper.selectById(targetId);
        if (source == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "投稿不存在");
        }
        if (target == null || target.getStatus() == null || target.getStatus() != 1) {
            throw new BusinessException("目标宝藏不存在或未发布");
        }
        if (source.getStatus() == null || (source.getStatus() != 0 && source.getStatus() != 1)) {
            throw new BusinessException("当前状态不能合并");
        }

        Long handlerId = operator == null ? null : operator.getId();
        // 先把来源的图片、投票与计数迁移到目标
        imageMapper.copyToTarget(id, targetId);
        voteMapper.copyToTarget(id, targetId);
        spotMapper.addVoteCounts(targetId,
                source.getWantCnt() == null ? 0 : source.getWantCnt(),
                source.getBeenCnt() == null ? 0 : source.getBeenCnt());
        // 条件更新为已合并(3)，返回 0 说明状态已被他人改动
        if (spotMapper.updateMerged(id, targetId, handlerId) == 0) {
            throw new BusinessException("该投稿状态已变化，请刷新后重试");
        }
        // 迁移完成后清理来源的附属数据，避免列表/详情重复展示
        imageMapper.deleteBySpotId(id);
        voteMapper.deleteBySpotId(id);

        notify(source, "宝藏投稿已合并",
                "你投稿的「" + source.getName() + "」已被合并到「" + target.getName() + "」。");
        operationLogService.record("spot", "merge", id,
                "宝藏#" + id + "「" + source.getName() + "」合并到 #" + targetId
                        + "「" + target.getName() + "」",
                operator, ip);
    }

    /** 动作对应的目标状态，仅用于日志文案。 */
    private int targetStatus(String action) {
        if ("approve".equals(action)) {
            return 1;
        }
        if ("reject".equals(action)) {
            return 2;
        }
        return 4;
    }

    private void notify(FoodSpot spot, String title, String content) {
        try {
            userNoticeService.send(spot.getSubmitterId(), 5, title, content, spot.getId());
        } catch (Exception e) {
            // 通知是旁路，失败不影响审核主事务
            log.warn("宝藏投稿通知发送失败, spotId={}", spot.getId(), e);
        }
    }

    private void decorate(SpotVO vo) {
        if (vo == null) {
            return;
        }
        vo.setCategoryDesc(SpotConstants.categoryDesc(vo.getCategory()));
        vo.setAreaTypeDesc(SpotConstants.areaDesc(vo.getAreaType()));
        vo.setStatusDesc(SpotConstants.statusDesc(vo.getStatus()));
    }
}
