package com.fugs.eat.service.impl;

import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.common.constant.SpotConstants;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.entity.FoodSpot;
import com.fugs.eat.entity.FoodSpotImage;
import com.fugs.eat.entity.FoodSpotVote;
import com.fugs.eat.mapper.FoodSpotImageMapper;
import com.fugs.eat.mapper.FoodSpotMapper;
import com.fugs.eat.mapper.FoodSpotVoteMapper;
import com.fugs.eat.service.FoodSpotService;
import com.fugs.eat.util.SpotDedupUtil;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.SpotVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 校外宝藏（FoodSpot）用户侧服务：投稿、浏览、搜索、投票。
 * <p>
 * 状态机：0 待审核 / 1 已发布 / 2 已驳回 / 3 已合并 / 4 已下线，本类只产生状态 0（投稿），
 * 审核流转由 {@link AdminSpotServiceImpl} 负责。对外展示（列表/详情/搜索）只放行状态 1。
 * <p>
 * 涉及表：food_spot、food_spot_image、food_spot_vote。投稿、投票在数据库事务内完成；
 * 限流为单机内存固定窗口（多实例部署需替换为 Redis）。
 */
@Service
public class FoodSpotServiceImpl implements FoodSpotService {

    /** 图片地址白名单：只接受本地上传目录的 jpg，防止写入外链或任意 URL。 */
    private static final Pattern UPLOAD_URL =
            Pattern.compile("^/upload/\\d{4}/\\d{2}/[a-f0-9]{32}\\.jpg$");
    /** 投稿限流窗口：每天。 */
    private static final long DAY = 24L * 60 * 60 * 1000;
    /** 投票限流窗口：每小时。 */
    private static final long HOUR = 60L * 60 * 1000;

    /** 单机固定窗口计数器，key 维度见 submit / vote。 */
    private final LocalCache<String, Integer> cache = new LocalCache<>();

    @Autowired
    private FoodSpotMapper spotMapper;

    @Autowired
    private FoodSpotImageMapper imageMapper;

    @Autowired
    private FoodSpotVoteMapper voteMapper;

    /**
     * 提交一条待审核宝藏投稿。
     * <p>
     * 业务规则：每个用户每天最多 3 次；店名+地址归一化后查重（dedupHash），
     * 已存在则拒绝；分类 1~6、区域 1~3、人均 0~9999；图片最多 3 张。
     * 副作用：写 food_spot（status=0，首图作封面）与 food_spot_image。
     * 并发下唯一索引可能抛 DuplicateKeyException，统一转成“已投稿”提示。
     *
     * @return 新建投稿主键
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submit(com.fugs.eat.dto.SpotSubmitDTO dto, LoginUserVO user) {
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        // 固定窗口限流：窗口内每次调用 +1，超过阈值即拒绝
        int count = cache.increment("spot:submit:" + user.getId(), DAY);
        if (count > 3) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "今天投稿次数已用完（每天最多 3 次）");
        }
        if (dto == null) {
            throw new BusinessException("请填写投稿内容");
        }

        String name = require(dto.getName(), 2, 40, "店名");
        String address = require(dto.getAddress(), 3, 100, "地址");
        String reason = require(dto.getReason(), 10, 300, "推荐理由");
        String landmark = trimToNull(dto.getLandmark());
        if (landmark != null && landmark.length() > 80) {
            throw new BusinessException("地标不能超过 80 个字");
        }
        String openTime = trimToNull(dto.getOpenTime());
        if (openTime != null && openTime.length() > 40) {
            throw new BusinessException("营业时间不能超过 40 个字");
        }
        int category = dto.getCategory() == null ? 1 : dto.getCategory();
        if (category < 1 || category > 6) {
            throw new BusinessException("请选择正确的分类");
        }
        int areaType = dto.getAreaType() == null ? 2 : dto.getAreaType();
        if (areaType < 1 || areaType > 3) {
            throw new BusinessException("请选择正确的区域");
        }
        BigDecimal price = dto.getPriceAvg();
        if (price != null && (price.compareTo(BigDecimal.ZERO) < 0
                || price.compareTo(new BigDecimal("9999")) > 0)) {
            throw new BusinessException("人均价格需在 0~9999 之间");
        }

        // 查重键由店名+地址归一化后 SHA-256 得到，先查后插以给出友好提示
        String hash = SpotDedupUtil.hash(name, address);
        if (spotMapper.selectByDedupHash(hash) != null) {
            throw new BusinessException("这家宝藏已经有人投稿过了，请先搜索");
        }

        // 解析并校验图片，图片按提交顺序 sort，首图作为封面
        List<FoodSpotImage> images = parseImages(dto.getImageUrls());
        FoodSpot spot = new FoodSpot();
        spot.setName(name);
        spot.setCategory(category);
        spot.setAreaType(areaType);
        spot.setAddress(address);
        spot.setLandmark(landmark);
        spot.setPriceAvg(price);
        spot.setOpenTime(openTime);
        spot.setReason(reason);
        spot.setSubmitterId(user.getId());
        // 投稿一律进入待审核，审核通过前不对外展示
        spot.setStatus(0);
        spot.setDedupHash(hash);
        if (!images.isEmpty()) {
            spot.setCoverUrl(images.get(0).getUrl());
        }
        try {
            spotMapper.insert(spot);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("这家宝藏已经有人投稿过了，请先搜索");
        }
        if (!images.isEmpty()) {
            for (FoodSpotImage image : images) {
                image.setSpotId(spot.getId());
            }
            imageMapper.batchInsert(images);
        }
        return spot.getId();
    }

    /**
     * 分页浏览已发布宝藏。pageSize 上限 24，避免一次拉取过多。
     * 只返回 status=1 的记录（过滤在 SQL 中完成）。
     */
    @Override
    public PageResult<SpotVO> listPublished(Integer category, Integer areaType, String keyword,
                                            int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 24);
        PageHelper.startPage(safePageNum, safePageSize);
        List<SpotVO> rows = spotMapper.selectPublished(category, areaType, trimToNull(keyword));
        PageInfo<SpotVO> pageInfo = new PageInfo<>(rows);
        decorate(rows);
        return PageResult.of(pageInfo.getTotal(), safePageNum, safePageSize, rows);
    }

    /**
     * 宝藏详情。仅已发布（status=1）可见；登录用户额外回填本人投票类型。
     */
    @Override
    public SpotVO detail(Long id, Long userId) {
        SpotVO vo = spotMapper.selectDetail(id);
        if (vo == null || vo.getStatus() == null || vo.getStatus() != 1) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        decorate(vo);
        vo.setImages(imageMapper.selectUrls(id));
        if (userId != null) {
            FoodSpotVote vote = voteMapper.selectByUserAndSpot(userId, id);
            vo.setMyVote(vote == null ? null : vote.getVoteType());
        }
        return vo;
    }

    /**
     * 关键词搜索已发布宝藏，单次最多 10 条；关键词为空或过长直接返回空列表。
     */
    @Override
    public List<SpotVO> search(String keyword, int limit) {
        String key = trimToNull(keyword);
        if (key == null || key.length() > 40) {
            return new ArrayList<>();
        }
        List<SpotVO> rows = spotMapper.searchPublished(key, Math.min(Math.max(limit, 1), 10));
        decorate(rows);
        return rows;
    }

    /**
     * 投票/取消投票。voteType：1 想去，2 去过。
     * <p>
     * 切换规则：未投过则新增并 +1；再次投相同类型则取消（删记录、-1）；
     * 投另一类型则改类型并同时调整两列计数。每用户每小时最多 20 次。
     * 副作用：写 food_spot_vote 并维护 food_spot 的 want_cnt/been_cnt 计数。
     * 用行锁读取宝藏，避免并发投票导致计数错乱。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SpotVO vote(Long spotId, int voteType, LoginUserVO user) {
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (voteType != 1 && voteType != 2) {
            throw new BusinessException("投票类型不合法");
        }
        // 按用户小时窗口限流
        int count = cache.increment("spot:vote:" + user.getId(), HOUR);
        if (count > 20) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "投票太频繁，请稍后再试");
        }
        FoodSpot spot = spotMapper.selectByIdForUpdate(spotId);
        if (spot == null || spot.getStatus() == null || spot.getStatus() != 1) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "宝藏不存在或未发布");
        }

        FoodSpotVote existing = voteMapper.selectByUserAndSpot(user.getId(), spotId);
        Integer current;
        if (existing == null) {
            // 首次投票：新增记录并给对应计数 +1
            FoodSpotVote vote = new FoodSpotVote();
            vote.setSpotId(spotId);
            vote.setUserId(user.getId());
            vote.setVoteType(voteType);
            voteMapper.insert(vote);
            if (voteType == 1) {
                spotMapper.incrWant(spotId);
            } else {
                spotMapper.incrBeen(spotId);
            }
            current = voteType;
        } else if (existing.getVoteType() != null && existing.getVoteType() == voteType) {
            // 重复投同一类型视为取消，删记录并回退计数
            voteMapper.deleteById(existing.getId());
            if (voteType == 1) {
                spotMapper.decrWant(spotId);
            } else {
                spotMapper.decrBeen(spotId);
            }
            current = null;
        } else {
            // 改投：更新类型，同时一列 +1、另一列 -1
            voteMapper.updateType(existing.getId(), voteType);
            if (voteType == 1) {
                spotMapper.incrWant(spotId);
                spotMapper.decrBeen(spotId);
            } else {
                spotMapper.incrBeen(spotId);
                spotMapper.decrWant(spotId);
            }
            current = voteType;
        }

        SpotVO vo = spotMapper.selectDetail(spotId);
        decorate(vo);
        vo.setMyVote(current);
        return vo;
    }

    /** 当前用户的所有投稿（含待审、驳回、下线等全部状态）。 */
    @Override
    public List<SpotVO> mine(Long userId) {
        List<SpotVO> rows = spotMapper.selectMine(userId);
        decorate(rows);
        return rows;
    }

    private void decorate(List<SpotVO> rows) {
        if (rows == null) {
            return;
        }
        for (SpotVO row : rows) {
            decorate(row);
        }
    }

    /** 为 VO 补齐分类/区域/状态的中文描述，不改变业务字段。 */
    private void decorate(SpotVO vo) {
        if (vo == null) {
            return;
        }
        vo.setCategoryDesc(SpotConstants.categoryDesc(vo.getCategory()));
        vo.setAreaTypeDesc(SpotConstants.areaDesc(vo.getAreaType()));
        vo.setStatusDesc(SpotConstants.statusDesc(vo.getStatus()));
    }

    /**
     * 解析逗号分隔的图片地址：最多 3 张，逐个校验上传白名单，并按下标写入 sort。
     * 非法地址直接拒绝，避免把任意 URL 落库。
     */
    private List<FoodSpotImage> parseImages(String raw) {
        List<FoodSpotImage> images = new ArrayList<>();
        String value = trimToNull(raw);
        if (value == null) {
            return images;
        }
        String[] parts = value.split(",");
        if (parts.length > 3) {
            throw new BusinessException("最多上传 3 张图片");
        }
        for (int i = 0; i < parts.length; i++) {
            String url = parts[i].trim();
            if (url.isEmpty()) {
                continue;
            }
            if (!UPLOAD_URL.matcher(url).matches()) {
                throw new BusinessException("图片地址不合法，请重新上传");
            }
            FoodSpotImage image = new FoodSpotImage();
            image.setUrl(url);
            image.setSort(i);
            images.add(image);
        }
        return images;
    }

    private String require(String value, int min, int max, String label) {
        String trimmed = trimToNull(value);
        if (trimmed == null || trimmed.length() < min) {
            throw new BusinessException(label + "至少 " + min + " 个字");
        }
        if (trimmed.length() > max) {
            throw new BusinessException(label + "不能超过 " + max + " 个字");
        }
        return trimmed;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
