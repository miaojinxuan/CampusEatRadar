package com.fugs.eat.service.impl;

import com.fugs.eat.algorithm.TagNormalizer;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.common.constant.BuddyConstants;
import com.fugs.eat.common.enums.AuditStatusEnum;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.ReplyDTO;
import com.fugs.eat.dto.ReviewAuditDTO;
import com.fugs.eat.dto.ReviewQueryDTO;
import com.fugs.eat.dto.ReviewSubmitDTO;
import com.fugs.eat.entity.Dish;
import com.fugs.eat.entity.Review;
import com.fugs.eat.entity.ReviewAppeal;
import com.fugs.eat.entity.ReviewReply;
import com.fugs.eat.mapper.DishMapper;
import com.fugs.eat.mapper.ReviewAppealMapper;
import com.fugs.eat.mapper.ReviewMapper;
import com.fugs.eat.mapper.ReviewReplyMapper;
import com.fugs.eat.moderation.ModerationDecision;
import com.fugs.eat.moderation.ModerationResult;
import com.fugs.eat.moderation.ModerationSource;
import com.fugs.eat.moderation.ModerationTargetType;
import com.fugs.eat.service.ContentModerationService;
import com.fugs.eat.service.ReviewService;
import com.fugs.eat.service.ScoreService;
import com.fugs.eat.service.TagService;
import com.fugs.eat.service.TasteProfileService;
import com.fugs.eat.service.UserNoticeService;
import com.fugs.eat.service.highlight.ReviewTrustService;
import com.fugs.eat.util.MaskUtil;
import com.fugs.eat.vo.AuditItemVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.ReviewReplyVO;
import com.fugs.eat.vo.ReviewVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 评价读写服务。
 *
 * <p>状态机：提交后固定为 PENDING（不可见）；审核只能从 PENDING 流转一次到 APPROVED / REJECTED。
 * 折叠（visibleStatus）与删除（deleted）是独立维度，互不改变审核状态。</p>
 *
 * <p>评分口径：审核通过、用户删除/撤销、后台删除/恢复都会调用 {@link ScoreService#recalcDish}，
 * 与删除操作保持对称，避免评分与可见评价不一致。</p>
 *
 * <p>权限边界：用户只能删除自己的评价；STALL 只能回复本档口评价，ADMIN 不限。
 * 事务内写操作失败统一抛出 {@link BusinessException} 回滚。</p>
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewServiceImpl.class);

    private static final int DEDUPE_HOURS = 24;
    private static final long RESTORE_SECONDS = 5L;
    private static final int MAX_CONTENT = 500;
    private static final int MAX_TAGS = 120;
    private static final int MAX_IMAGES = 1000;
    private static final int MAX_REJECT_REASON = 100;
    private static final int MAX_REPLY = 300;
    private static final int MAX_IMAGES_CNT = 3;

    /** 只接受 UploadService 生成的文件名，避免把任意字符串塞进 img src。 */
    private static final Pattern IMAGE_URL =
            Pattern.compile("^/upload/\\d{4}/\\d{2}/[a-f0-9]{32}\\.jpg$");

    /** 有用投票幂等：单机内存去重，多实例部署时要换成 review_like 表。 */
    private final LocalCache<String, Boolean> usefulCache = new LocalCache<>();

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private ReviewReplyMapper reviewReplyMapper;

    @Autowired
    private ReviewTrustService reviewTrustService;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private UserNoticeService userNoticeService;

    @Autowired
    private TagService tagService;

    @Autowired
    private TasteProfileService tasteProfileService;

    @Autowired
    private ContentModerationService moderationService;

    @Autowired
    private ReviewAppealMapper reviewAppealMapper;
    /**
     * 提交评价：校验分值/文本长度 → 图片地址白名单 → 菜品可用性 → 同一菜品 24 小时去重。
     * 新评价一律 PENDING 且不可见，审核通过后才参与评分；IP/UA 仅存 SHA-256，不落明文。
     *
     * @return 新评价主键
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submit(ReviewSubmitDTO dto, LoginUserVO user, String ip, String userAgent) {
        if (dto.getDishId() == null) {
            throw new BusinessException("请选择要评价的菜品");
        }
        checkScore(dto.getScoreOverall(), "总评");
        checkOptionalScore(dto.getScoreTaste(), "口味");
        checkOptionalScore(dto.getScorePortion(), "分量");
        checkOptionalScore(dto.getScoreValue(), "性价比");
        checkOptionalScore(dto.getScoreHygiene(), "卫生");

        String content = trimToNull(dto.getContent());
        String tags = trimToNull(dto.getTags());
        String imageUrls = trimToNull(dto.getImageUrls());
        if (content != null && content.length() > MAX_CONTENT) {
            throw new BusinessException("评价内容最多 " + MAX_CONTENT + " 字");
        }
        if (tags != null && tags.length() > MAX_TAGS) {
            throw new BusinessException("标签过多");
        }
        if (imageUrls != null && imageUrls.length() > MAX_IMAGES) {
            throw new BusinessException("图片过多");
        }
        imageUrls = sanitizeImages(imageUrls);

        Dish dish = dishMapper.selectById(dto.getDishId());
        if (dish == null || (dish.getStatus() != null && dish.getStatus() == 0)) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "菜品不存在或已下架");
        }

        if (reviewMapper.countRecent(user.getId(), dto.getDishId(), DEDUPE_HOURS) > 0) {
            throw new BusinessException("同一道菜 " + DEDUPE_HOURS + " 小时内只能评价一次，明天再来吧");
        }

        Review review = new Review();
        review.setDishId(dish.getId());
        review.setStallId(dish.getStallId());
        review.setUserId(user.getId());
        review.setScoreOverall(dto.getScoreOverall());
        review.setScoreTaste(dto.getScoreTaste());
        review.setScorePortion(dto.getScorePortion());
        review.setScoreValue(dto.getScoreValue());
        review.setScoreHygiene(dto.getScoreHygiene());
        review.setContent(content);
        review.setTags(tags);
        review.setImageUrls(imageUrls);
        review.setIsAnon(dto.getIsAnon() != null && dto.getIsAnon() == 1 ? 1 : 0);
        ModerationResult moderation = moderationService.moderate(
                ModerationTargetType.REVIEW, user.getId(), content, dish.getId(), dish.getStallId());
        review.setAuditStatus(auditStatus(moderation.getDecision()));
        if (moderation.getDecision() == ModerationDecision.REJECT) {
            review.setRejectReason("内容不符合社区规范，已自动驳回，可申诉");
        }
        review.setVisibleStatus(0);
        review.setRiskScore(moderation.getScore());
        review.setModerationSource(ModerationSource.AUTO.getCode());
        review.setModeratedAt(LocalDateTime.now());
        review.setIpHash(sha256(ip));
        review.setDeviceHash(sha256(userAgent));

        reviewMapper.insert(review);
        moderationService.record(ModerationTargetType.REVIEW, review.getId(), user.getId(), content,
                moderation, ModerationSource.AUTO);

        if (moderation.getDecision() == ModerationDecision.PASS) {
            scoreService.recalcDish(review.getDishId());
            tasteProfileService.markDirty(user.getId());
        } else if (moderation.getDecision() == ModerationDecision.REJECT) {
            notifyUser(user.getId(), 1, "评价未通过",
                    "「" + dish.getName() + "」的评价内容不符合社区规范，可在“我的评价”申诉。",
                    review.getId());
        }

        // M13：仅未被驳回的评价把快捷标签同步进标签底座
        if (moderation.getDecision() != ModerationDecision.REJECT) {
            for (String name : TagNormalizer.split(tags)) {
                Long tagId = tagService.findOrCreateEnabled(name, 4);
                if (tagId != null) {
                    tagService.attach(tagId, BuddyConstants.TARGET_TYPE_REVIEW, review.getId());
                }
            }
        }
        return review.getId();
    }

    @Override
    public List<ReviewVO> listApproved(Long dishId) {
        List<ReviewVO> list = reviewMapper.selectApprovedByDish(dishId);
        decorate(list, true);
        return list;
    }

    @Override
    public PageResult<ReviewVO> mine(Long userId, int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 20);

        PageHelper.startPage(safePageNum, safePageSize);
        List<ReviewVO> rows = reviewMapper.selectMine(userId);
        PageInfo<ReviewVO> pageInfo = new PageInfo<>(rows);
        decorate(rows, false);
        return PageResult.of(pageInfo.getTotal(), safePageNum, safePageSize, rows);
    }

    /**
     * 用户软删除自己的评价，并在同一事务内重算菜品评分，避免“已删除但仍计分”的中间态。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, LoginUserVO user) {
        Review review = requireReview(id);
        if (!review.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能删除自己的评价");
        }
        if (review.getDeleted() != null && review.getDeleted() == 1) {
            throw new BusinessException("评价已删除");
        }
        if (reviewMapper.softDelete(id, user.getId()) == 0) {
            throw new BusinessException("评价已删除");
        }
        scoreService.recalcDish(review.getDishId());
        tasteProfileService.markDirty(review.getUserId());
    }

    /**
     * 撤销删除：仅限删除后 5 秒内的误操作窗口，撤销成功同样重算评分，与删除对称。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restore(Long id, LoginUserVO user) {
        Review review = requireReview(id);
        if (!review.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能撤销自己的删除操作");
        }
        if (review.getDeleted() == null || review.getDeleted() == 0) {
            throw new BusinessException("评价未处于删除状态");
        }
        if (review.getDeletedTime() == null
                || Duration.between(review.getDeletedTime(), LocalDateTime.now()).getSeconds() > RESTORE_SECONDS) {
            throw new BusinessException("超过 5 秒，已无法撤销");
        }
        if (reviewMapper.restore(id, user.getId()) == 0) {
            throw new BusinessException("撤销失败，请刷新后重试");
        }
        scoreService.recalcDish(review.getDishId());
        tasteProfileService.markDirty(review.getUserId());
    }

    /**
     * 标记有用：仅已通过审核的评价可投票；同一用户重复点击直接返回当前计数（幂等）。
     *
     * @return 最新有用数
     */
    @Override
    public int markUseful(Long id, LoginUserVO user) {
        Review review = reviewMapper.selectById(id);
        if (review == null || (review.getDeleted() != null && review.getDeleted() == 1)) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "评价不存在");
        }
        if (review.getAuditStatus() == null || review.getAuditStatus() != AuditStatusEnum.APPROVED.getCode()) {
            throw new BusinessException("只有已通过的评价可以标记有用");
        }
        String key = "useful:" + id + ":" + user.getId();
        if (usefulCache.get(key) != null) {
            return reviewMapper.selectUsefulCount(id);
        }
        reviewMapper.increaseUseful(id);
        usefulCache.put(key, Boolean.TRUE, 30L * 24 * 3600 * 1000);
        return reviewMapper.selectUsefulCount(id);
    }

    /**
     * 回复评价：仅已通过审核且未删除的评价可回复；STALL 只能回复本档口，ADMIN 不限。
     * 回复后递增回复数；非作者本人回复时给作者发站内信（失败不影响主流程）。
     *
     * @return 该评价所属菜品 ID，供前端跳转
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long reply(Long reviewId, ReplyDTO dto, LoginUserVO user) {
        String content = trimToNull(dto.getContent());
        if (content == null) {
            throw new BusinessException("回复内容不能为空");
        }
        if (content.length() > MAX_REPLY) {
            throw new BusinessException("回复最多 " + MAX_REPLY + " 字");
        }
        Review review = requireReview(reviewId);
        if (review.getDeleted() != null && review.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "评价不存在");
        }
        if (review.getAuditStatus() == null || review.getAuditStatus() != AuditStatusEnum.APPROVED.getCode()) {
            throw new BusinessException("只能回复已通过的评价");
        }
        if (!RoleEnum.ADMIN.name().equals(user.getRole())) {
            if (!RoleEnum.STALL.name().equals(user.getRole())
                    || user.getStallId() == null
                    || !user.getStallId().equals(review.getStallId())) {
                throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能回复自己档口的评价");
            }
        }

        ModerationResult moderation = moderationService.moderate(
                ModerationTargetType.REVIEW_REPLY, user.getId(), content, review.getDishId(), review.getStallId());
        ReviewReply reply = new ReviewReply();
        reply.setReviewId(reviewId);
        reply.setUserId(user.getId());
        reply.setContent(content);
        reply.setAuditStatus(auditStatus(moderation.getDecision()));
        reply.setRiskScore(moderation.getScore());
        reply.setModerationSource(ModerationSource.AUTO.getCode());
        reply.setModeratedAt(LocalDateTime.now());
        reviewReplyMapper.insert(reply);
        moderationService.record(ModerationTargetType.REVIEW_REPLY, reply.getId(), user.getId(), content,
                moderation, ModerationSource.AUTO);
        if (moderation.getDecision() == ModerationDecision.PASS) {
            reviewMapper.increaseReplyCnt(reviewId);
            if (!user.getId().equals(review.getUserId())) {
                notifyUser(review.getUserId(), 2, "收到新回复",
                        "「" + dishName(review.getDishId()) + "」的评价收到回复：" + content, reviewId);
            }
        } else if (moderation.getDecision() == ModerationDecision.REJECT) {
            notifyUser(user.getId(), 2, "回复未通过",
                    "回复内容不符合社区规范，已自动隐藏。", reviewId);
        }
        return review.getDishId();
    }

    @Override
    public List<ReviewReplyVO> pendingReplies() {
        List<ReviewReplyVO> list = reviewReplyMapper.selectPending();
        for (ReviewReplyVO reply : list) {
            reply.setModerationSourceDesc(sourceDesc(reply.getModerationSource()));
            reply.setContent(MaskUtil.maskSensitive(reply.getContent()));
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditReply(Long id, boolean pass) {
        ReviewReply reply = reviewReplyMapper.selectById(id);
        if (reply == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "回复不存在");
        }
        if (reply.getAuditStatus() == null || reply.getAuditStatus() != 0) {
            throw new BusinessException("该回复已审核");
        }
        if (reviewReplyMapper.updateAuditStatus(id, pass ? 1 : 3) == 0) {
            throw new BusinessException("该回复已审核");
        }
        if (pass) {
            reviewMapper.increaseReplyCnt(reply.getReviewId());
            Review review = reviewMapper.selectById(reply.getReviewId());
            if (review != null && !reply.getUserId().equals(review.getUserId())) {
                notifyUser(review.getUserId(), 2, "收到新回复",
                        "「" + dishName(review.getDishId()) + "」的评价收到回复：" + reply.getContent(),
                        reply.getReviewId());
            }
        }
    }

    /** 作者申诉：自动驳回 → 待审，并写申诉记录与审核来源。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appeal(Long reviewId, String reason, LoginUserVO user) {
        Review review = requireReview(reviewId);
        if (!review.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能申诉自己的评价");
        }
        if (review.getAuditStatus() == null
                || (review.getAuditStatus() != AuditStatusEnum.REJECTED.getCode()
                && review.getAuditStatus() != 3)) {
            throw new BusinessException("只有被驳回的评价可以申诉");
        }
        String text = trimToNull(reason);
        if (text == null || text.length() < 2 || text.length() > 300) {
            throw new BusinessException("请填写 2~300 字的申诉理由");
        }
        if (reviewAppealMapper.countPendingByReview(reviewId) > 0) {
            throw new BusinessException("该评价已提交过申诉");
        }
        ReviewAppeal appeal = new ReviewAppeal();
        appeal.setReviewId(reviewId);
        appeal.setUserId(user.getId());
        appeal.setContent(text);
        reviewAppealMapper.insert(appeal);
        if (reviewMapper.appealToPending(reviewId, user.getId()) == 0) {
            throw new BusinessException("申诉失败，请刷新后重试");
        }
        moderationService.markAppeal(ModerationTargetType.REVIEW, reviewId, user.getId(), review.getContent());
    }

    /**
     * 审核队列：分页读取待审/已审列表；内容统一打码后再返回，避免后台泄露用户隐私。
     */
    @Override
    public PageResult<AuditItemVO> auditQueue(ReviewQueryDTO query) {
        int pageNum = Math.max(query.getPageNum(), 1);
        int pageSize = Math.min(Math.max(query.getPageSize(), 1), 20);
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);

        PageHelper.startPage(pageNum, pageSize);
        List<AuditItemVO> rows = reviewMapper.selectAuditQueue(query.getStatus(), query.getSource());
        PageInfo<AuditItemVO> pageInfo = new PageInfo<>(rows);
        for (AuditItemVO item : rows) {
            item.setContent(MaskUtil.maskSensitive(item.getContent()));
            AuditStatusEnum status = AuditStatusEnum.fromCode(item.getAuditStatus());
            item.setAuditStatusDesc(status == null ? "" : status.getDesc());
            item.setModerationSourceDesc(sourceDesc(item.getModerationSource()));
        }
        reviewTrustService.enrichAudit(rows);
        return PageResult.of(pageInfo.getTotal(), pageNum, pageSize, rows);
    }

    /**
     * 审核状态机：仅 PENDING 可流转到 APPROVED / REJECTED，重复审核直接报错。
     * 使用行锁读取（selectByIdForUpdate）防止并发审核；驳回必须带理由。
     * 通过后立即重算评分并通知作者，整个流转在同一事务内完成。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long reviewId, ReviewAuditDTO dto) {
        Integer target = dto.getTarget();
        if (target == null
                || (target != AuditStatusEnum.APPROVED.getCode() && target != AuditStatusEnum.REJECTED.getCode())) {
            throw new BusinessException("审核结果不合法");
        }
        String reason = trimToNull(dto.getReason());
        if (target == AuditStatusEnum.REJECTED.getCode() && reason == null) {
            throw new BusinessException("驳回必须填写理由");
        }
        if (reason != null && reason.length() > MAX_REJECT_REASON) {
            throw new BusinessException("驳回理由最多 " + MAX_REJECT_REASON + " 字");
        }

        Review review = reviewMapper.selectByIdForUpdate(reviewId);
        if (review == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "评价不存在");
        }
        if (review.getDeleted() != null && review.getDeleted() == 1) {
            throw new BusinessException("评价已删除，无法审核");
        }
        if (review.getAuditStatus() == null || review.getAuditStatus() != AuditStatusEnum.PENDING.getCode()) {
            throw new BusinessException("该评价已审核");
        }

        int rows = reviewMapper.updateAudit(reviewId, target,
                target == AuditStatusEnum.REJECTED.getCode() ? reason : null);
        if (rows == 0) {
            throw new BusinessException("该评价已审核");
        }
        if (target == AuditStatusEnum.APPROVED.getCode()) {
            scoreService.recalcDish(review.getDishId());
            tasteProfileService.markDirty(review.getUserId());
        }

        boolean approved = target == AuditStatusEnum.APPROVED.getCode();
        notifyUser(review.getUserId(), 1,
                approved ? "评价已通过" : "评价未通过",
                "「" + dishName(review.getDishId()) + "」的评价"
                        + (approved ? "已通过审核，已计入评分。" : "未通过：" + reason),
                reviewId);
    }

    /**
     * 后台折叠：只改可见标记，不改变审核状态、不触发评分重算——用于“保留评价但暂不展示”。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminHide(Long reviewId) {
        Review review = requireReview(reviewId);
        if (review.getDeleted() != null && review.getDeleted() == 1) {
            throw new BusinessException("评价已删除，无法折叠");
        }
        if (review.getVisibleStatus() == null || review.getVisibleStatus() != 1) {
            reviewMapper.updateVisibleStatus(reviewId, 1);
        }
    }

    /**
     * 后台删除：不受 5 秒撤销窗口限制，删除后重算评分（与用户软删同一口径）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminDelete(Long reviewId) {
        Review review = requireReview(reviewId);
        if (review.getDeleted() != null && review.getDeleted() == 1) {
            throw new BusinessException("评价已删除");
        }
        if (reviewMapper.adminDelete(reviewId) == 0) {
            throw new BusinessException("评价已删除");
        }
        scoreService.recalcDish(review.getDishId());
        tasteProfileService.markDirty(review.getUserId());
    }

    /**
     * 后台恢复已删除评价；恢复后重算评分，保证与删除操作对称。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminRestore(Long reviewId) {
        Review review = requireReview(reviewId);
        reviewMapper.approveAny(reviewId);
        scoreService.recalcDish(review.getDishId());
        tasteProfileService.markDirty(review.getUserId());
    }

    private int auditStatus(ModerationDecision decision) {
        if (decision == ModerationDecision.PASS) {
            return AuditStatusEnum.APPROVED.getCode();
        }
        if (decision == ModerationDecision.REJECT) {
            return AuditStatusEnum.REJECTED.getCode();
        }
        return AuditStatusEnum.PENDING.getCode();
    }

    private String sourceDesc(Integer source) {
        if (source == null) {
            return "";
        }
        switch (source) {
            case 1:
                return "自动";
            case 2:
                return "人工";
            case 3:
                return "申诉";
            case 4:
                return "抽样";
            default:
                return "";
        }
    }

    /** 站内信属非核心链路：发送失败只记 warn，不回滚主事务。 */
    private void notifyUser(Long userId, int type, String title, String content, Long refId) {
        try {
            userNoticeService.send(userId, type, title, content, refId);
        } catch (Exception e) {
            log.warn("站内信写入失败 userId={}, type={}, refId={}", userId, type, refId, e);
        }
    }

    /** 取菜品名拼通知文案；查询失败时兜底为“菜品”，不影响通知发送。 */
    private String dishName(Long dishId) {
        try {
            Dish dish = dishMapper.selectById(dishId);
            return dish == null ? "菜品" : dish.getName();
        } catch (Exception e) {
            return "菜品";
        }
    }

    /** 统一读取评价，不存在直接抛 404，避免各调用点重复判空。 */
    private Review requireReview(Long id) {
        Review review = id == null ? null : reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "评价不存在");
        }
        return review;
    }

    /**
     * 展示层统一装饰：内容打码 + 状态中文；withReplies 时用一次 IN 查询填充回复，避免 N+1。
     */
    private void decorate(List<ReviewVO> list, boolean withReplies) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>(list.size());
        for (ReviewVO vo : list) {
            vo.setContent(MaskUtil.maskSensitive(vo.getContent()));
            if (vo.getDeleted() != null && vo.getDeleted() == 1) {
                vo.setAuditStatusDesc("已删除");
            } else {
                AuditStatusEnum status = AuditStatusEnum.fromCode(vo.getAuditStatus());
                vo.setAuditStatusDesc(status == null ? "" : status.getDesc());
            }
            ids.add(vo.getId());
        }
        reviewTrustService.enrichReviews(list);
        if (!withReplies) {
            return;
        }
        List<ReviewReplyVO> replies = reviewReplyMapper.selectByReviewIds(ids);
        Map<Long, List<ReviewReplyVO>> grouped = new HashMap<>();
        for (ReviewReplyVO reply : replies) {
            reply.setContent(MaskUtil.maskSensitive(reply.getContent()));
            grouped.computeIfAbsent(reply.getReviewId(), k -> new ArrayList<>()).add(reply);
        }
        for (ReviewVO vo : list) {
            List<ReviewReplyVO> own = grouped.get(vo.getId());
            if (own != null) {
                vo.setReplies(own);
            }
        }
    }

    /** 总评分必填，且必须落在 1-5 星。 */
    private void checkScore(Integer score, String label) {
        if (score == null) {
            throw new BusinessException(label + "不能为空");
        }
        if (score < 1 || score > 5) {
            throw new BusinessException(label + "需在 1-5 星之间");
        }
    }

    /** 分项评分可空；一旦填写就必须合法。 */
    private void checkOptionalScore(Integer score, String label) {
        if (score != null && (score < 1 || score > 5)) {
            throw new BusinessException(label + "需在 1-5 星之间");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** 逗号分隔的图片地址，逐个校验到本站上传路径，最多 3 张。 */
    private String sanitizeImages(String imageUrls) {
        if (imageUrls == null) {
            return null;
        }
        String[] parts = imageUrls.split(",");
        List<String> valid = new ArrayList<>();
        for (String part : parts) {
            String url = part.trim();
            if (url.isEmpty()) {
                continue;
            }
            if (!IMAGE_URL.matcher(url).matches()) {
                throw new BusinessException("图片地址不合法，请重新上传");
            }
            valid.add(url);
        }
        if (valid.size() > MAX_IMAGES_CNT) {
            throw new BusinessException("最多上传 " + MAX_IMAGES_CNT + " 张图片");
        }
        return valid.isEmpty() ? null : String.join(",", valid);
    }

    /** 风控字段只存哈希：可判断“同一 IP/设备”但无法还原原文。 */
    private String sha256(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(text.trim().getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }
}
