package com.fugs.eat.service.impl;

import com.fugs.eat.algorithm.BottleDistributor;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.common.constant.BottleConstants;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.BottleReplyDTO;
import com.fugs.eat.dto.BottleReportDTO;
import com.fugs.eat.dto.BottleSaveDTO;
import com.fugs.eat.entity.DriftBottle;
import com.fugs.eat.entity.DriftBottlePick;
import com.fugs.eat.entity.DriftBottleReply;
import com.fugs.eat.entity.DriftBottleReport;
import com.fugs.eat.mapper.DriftBottleMapper;
import com.fugs.eat.mapper.DriftBottlePickMapper;
import com.fugs.eat.mapper.DriftBottleReplyMapper;
import com.fugs.eat.mapper.DriftBottleReportMapper;
import com.fugs.eat.moderation.ModerationDecision;
import com.fugs.eat.moderation.ModerationResult;
import com.fugs.eat.moderation.ModerationSource;
import com.fugs.eat.moderation.ModerationTargetType;
import com.fugs.eat.service.BottleService;
import com.fugs.eat.service.ContentModerationService;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.service.TagService;
import com.fugs.eat.service.TasteProfileService;
import com.fugs.eat.service.UserNoticeService;
import com.fugs.eat.vo.BottleReplyVO;
import com.fugs.eat.vo.BottleReportVO;
import com.fugs.eat.vo.BottleVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.TagVO;
import com.fugs.eat.vo.TasteProfileVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * M15 干饭漂流瓶服务。
 * <p>
 * 分发只取近 50 条候选，按同食堂、共同标签、同时段、24 小时内、无人回应加权后取 3 条；
 * 捞取记录唯一键保证同一瓶不会重复分发给同一人。所有文本先做联系方式和敏感词校验，
 * 投瓶/回应先发后审，举报满 3 次自动下线。
 */
@Service
public class BottleServiceImpl implements BottleService {

    private static final Logger log = LoggerFactory.getLogger(BottleServiceImpl.class);

    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int CANDIDATE_LIMIT = 50;

    private final LocalCache<String, Integer> cache = new LocalCache<>();

    @Value("${bottle.enabled:true}")
    private boolean enabled;

    @Autowired
    private DriftBottleMapper bottleMapper;

    @Autowired
    private DriftBottleReplyMapper replyMapper;

    @Autowired
    private DriftBottlePickMapper pickMapper;

    @Autowired
    private DriftBottleReportMapper reportMapper;

    @Autowired
    private TagService tagService;

    @Autowired
    private TasteProfileService tasteProfileService;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private ContentModerationService moderationService;

    @Autowired
    private UserNoticeService userNoticeService;

    // ==================== 捞瓶 ====================

    @Override
    public List<BottleVO> today(Long userId) {
        ensureEnabled();
        LocalDate today = LocalDate.now();
        List<BottleVO> list = bottleMapper.selectTodayPicked(userId, today);
        if (list == null || list.isEmpty()) {
            pickBatch(userId, today);
            list = bottleMapper.selectTodayPicked(userId, today);
        }
        decorate(list, userId);
        return list;
    }

    @Override
    public List<BottleVO> refresh(Long userId) {
        ensureEnabled();
        int used = cache.increment("bottle:refresh:" + userId, DAY);
        if (used > BottleConstants.MAX_DAILY_REFRESH) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "今天换批次次数已用完，明天再来");
        }
        LocalDate today = LocalDate.now();
        pickBatch(userId, today);
        List<BottleVO> list = bottleMapper.selectTodayPicked(userId, today);
        decorate(list, userId);
        return list;
    }

    private void pickBatch(Long userId, LocalDate today) {
        LocalDateTime now = LocalDateTime.now();
        List<BottleVO> candidates = bottleMapper.selectCandidates(userId, now, CANDIDATE_LIMIT);
        if (candidates == null || candidates.isEmpty()) {
            return;
        }
        TasteProfileVO profile = tasteProfileService.getProfile(userId, userId);
        BottleDistributor.Context context = new BottleDistributor.Context();
        context.setNow(now);
        context.setViewerTags(new HashSet<>(profile.getTopTags()));
        if (profile.getCanteenTop() != null && !profile.getCanteenTop().isEmpty()) {
            context.setViewerCanteenName(profile.getCanteenTop().get(0));
        }

        List<BottleDistributor.Candidate> inputs = new ArrayList<>();
        for (BottleVO vo : candidates) {
            BottleDistributor.Candidate candidate = new BottleDistributor.Candidate();
            candidate.setBottleId(vo.getId());
            candidate.setCanteenName(vo.getCanteenName());
            candidate.setReplyCnt(vo.getReplyCnt());
            candidate.setPickCnt(vo.getPickCnt());
            candidate.setCreateTime(vo.getCreateTime());
            if (vo.getTagNames() != null && !vo.getTagNames().isEmpty()) {
                candidate.setTags(Arrays.asList(vo.getTagNames().split(",")));
            }
            inputs.add(candidate);
        }
        List<BottleDistributor.Candidate> chosen = BottleDistributor.rank(
                inputs, context, System.nanoTime() ^ userId);
        for (BottleDistributor.Candidate candidate : chosen) {
            DriftBottlePick pick = new DriftBottlePick();
            pick.setBottleId(candidate.getBottleId());
            pick.setUserId(userId);
            pick.setPickDate(today);
            pickMapper.insertIgnore(pick);
        }
    }

    // ==================== 详情 ====================

    @Override
    public BottleVO detail(Long id, Long viewerId, boolean admin) {
        ensureEnabled();
        BottleVO vo = bottleMapper.selectDetail(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "瓶子不存在");
        }
        boolean mine = viewerId != null && viewerId.equals(vo.getUserId());
        if (!admin && !mine && vo.getStatus() != BottleConstants.STATUS_DRIFTING) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "瓶子不存在或已结束");
        }
        decorateOne(vo, viewerId);
        vo.setTags(tagService.tagsOf(BottleConstants.TARGET_TYPE_BOTTLE, id));

        Integer acted = pickMapper.selectActed(id, viewerId);
        vo.setReported(acted != null && acted == 2);
        DriftBottleReply myReply = replyMapper.selectByBottleAndUser(id, viewerId);
        vo.setReplied(myReply != null);
        vo.setCanReply(vo.getStatus() == BottleConstants.STATUS_DRIFTING && !mine && myReply == null);

        List<BottleReplyVO> replies = replyMapper.selectByBottle(id, admin || mine);
        decorateReplies(replies, viewerId);
        vo.setReplies(replies);
        return vo;
    }

    // ==================== 投瓶 / 收瓶 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long userId, BottleSaveDTO dto) {
        ensureEnabled();
        int used = cache.increment("bottle:create:" + userId, DAY);
        if (used > BottleConstants.MAX_DAILY_CREATE) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "今天投瓶次数已用完，明天再来");
        }
        if (dto.getType() == null || dto.getType() < 1 || dto.getType() > 3) {
            throw new BusinessException("请选择瓶子类型");
        }
        String content = checkContent(dto.getContent(), 80);

        DriftBottle bottle = new DriftBottle();
        bottle.setUserId(userId);
        bottle.setType(dto.getType());
        bottle.setContent(content);
        if (dto.getDishId() != null) {
            BottleVO spot = bottleMapper.selectDishSpot(dto.getDishId());
            if (spot == null) {
                throw new BusinessException("关联的菜品不存在或已下架");
            }
            bottle.setDishId(spot.getDishId());
            bottle.setStallId(spot.getStallId());
            bottle.setCanteenId(spot.getCanteenId());
        }
        bottle.setExpireTime(LocalDateTime.now().plusDays(BottleConstants.EXPIRE_DAYS));
        ModerationResult moderation = moderationService.moderate(
                ModerationTargetType.BOTTLE, userId, content, bottle.getDishId(), bottle.getStallId());
        bottle.setStatus(bottleStatus(moderation.getDecision()));
        bottle.setRiskScore(moderation.getScore());
        bottle.setModerationSource(ModerationSource.AUTO.getCode());
        bottle.setModeratedAt(LocalDateTime.now());
        if (moderation.getDecision() == ModerationDecision.REJECT) {
            bottle.setAuditReason("内容不符合社区规范，已自动驳回，可申诉");
        }
        bottleMapper.insert(bottle);
        moderationService.record(ModerationTargetType.BOTTLE, bottle.getId(), userId, content,
                moderation, ModerationSource.AUTO);
        if (moderation.getDecision() == ModerationDecision.REJECT) {
            notify(userId, "漂流瓶未通过", "内容不符合社区规范，可在“我的漂流瓶”申诉。", bottle.getId());
        }

        if (bottle.getStatus() != BottleConstants.STATUS_OFFLINE && dto.getTagIds() != null) {
            Set<Long> tagIds = new LinkedHashSet<>(dto.getTagIds());
            if (tagIds.size() > 3) {
                throw new BusinessException("标签最多选择 3 个");
            }
            for (Long tagId : tagIds) {
                tagService.attach(tagId, BottleConstants.TARGET_TYPE_BOTTLE, bottle.getId());
            }
        }
        return bottle.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(Long id, Long userId) {
        if (bottleMapper.closeByAuthor(id, userId) == 0) {
            throw new BusinessException("只有漂流中的瓶子可以收瓶");
        }
    }

    /** 自动驳回后的申诉：回待审队列，由人工最终判断。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appeal(Long id, Long userId) {
        if (bottleMapper.appealToPending(id, userId) == 0) {
            throw new BusinessException("只有被自动驳回的瓶子可以申诉");
        }
        DriftBottle bottle = bottleMapper.selectById(id);
        moderationService.markAppeal(ModerationTargetType.BOTTLE, id, userId,
                bottle == null ? "" : bottle.getContent());
    }

    // ==================== 回应 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reply(Long bottleId, Long userId, BottleReplyDTO dto) {
        ensureEnabled();
        int used = cache.increment("bottle:reply:" + userId, DAY);
        if (used > BottleConstants.MAX_DAILY_REPLY) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "今天回应次数已用完，明天再来");
        }
        DriftBottle bottle = bottleMapper.selectByIdForUpdate(bottleId);
        if (bottle == null || bottle.getStatus() != BottleConstants.STATUS_DRIFTING
                || bottle.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("这瓶已经不在漂流中");
        }
        if (userId.equals(bottle.getUserId())) {
            throw new BusinessException("不能回应自己的瓶子");
        }
        if (bottle.getReplyCnt() != null && bottle.getReplyCnt() >= BottleConstants.MAX_REPLY_PER_BOTTLE) {
            throw new BusinessException("这瓶已经满 5 条回应了");
        }
        if (replyMapper.selectByBottleAndUser(bottleId, userId) != null) {
            throw new BusinessException("你已经回应过这个瓶子");
        }
        String content = checkContent(dto.getContent(), 60);

        DriftBottleReply reply = new DriftBottleReply();
        reply.setBottleId(bottleId);
        reply.setUserId(userId);
        reply.setContent(content);
        if (dto.getDishId() != null) {
            BottleVO spot = bottleMapper.selectDishSpot(dto.getDishId());
            if (spot == null) {
                throw new BusinessException("关联的菜品不存在或已下架");
            }
            reply.setDishId(spot.getDishId());
        }
        ModerationResult moderation = moderationService.moderate(
                ModerationTargetType.BOTTLE_REPLY, userId, content, reply.getDishId(), null);
        reply.setStatus(replyStatus(moderation.getDecision()));
        reply.setRiskScore(moderation.getScore());
        reply.setModerationSource(ModerationSource.AUTO.getCode());
        reply.setModeratedAt(LocalDateTime.now());
        replyMapper.insert(reply);
        moderationService.record(ModerationTargetType.BOTTLE_REPLY, reply.getId(), userId, content,
                moderation, ModerationSource.AUTO);
        if (moderation.getDecision() == ModerationDecision.REJECT) {
            notify(userId, "回应未通过", "回应内容不符合社区规范，已自动隐藏。", bottleId);
        } else {
            if (bottleMapper.incrementReplyCnt(bottleId) == 0) {
                throw new BusinessException("这瓶已经满 5 条回应了");
            }
            if (bottle.getReplyCnt() != null
                    && bottle.getReplyCnt() + 1 >= BottleConstants.MAX_REPLY_PER_BOTTLE) {
                bottleMapper.auditStatus(bottleId, BottleConstants.STATUS_DRIFTING,
                        BottleConstants.STATUS_FULL, "回应达到 5 条封顶");
            }
        }
        pickMapper.markActed(bottleId, userId, 1);
    }

    // ==================== 举报 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void report(Long userId, BottleReportDTO dto) {
        ensureEnabled();
        Integer targetType = dto.getTargetType();
        if (targetType == null || (targetType != DriftBottleReport.TARGET_BOTTLE
                && targetType != DriftBottleReport.TARGET_REPLY) || dto.getTargetId() == null) {
            throw new BusinessException("举报对象不正确");
        }
        String reason = dto.getReason() == null ? "" : dto.getReason().trim();
        if (reason.length() < 2 || reason.length() > 50) {
            throw new BusinessException("请填写 2~50 字的举报原因");
        }

        DriftBottleReport report = new DriftBottleReport();
        report.setTargetType(targetType);
        report.setTargetId(dto.getTargetId());
        report.setUserId(userId);
        report.setReason(reason);
        try {
            reportMapper.insert(report);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("你已经举报过这条内容");
        }

        if (targetType == DriftBottleReport.TARGET_BOTTLE) {
            DriftBottle bottle = bottleMapper.selectByIdForUpdate(dto.getTargetId());
            if (bottle == null || bottle.getStatus() == BottleConstants.STATUS_OFFLINE) {
                throw new BusinessException("举报对象不存在或已下线");
            }
            bottleMapper.incrementReportCnt(dto.getTargetId());
            int reportCnt = (bottle.getReportCnt() == null ? 0 : bottle.getReportCnt()) + 1;
            if (reportCnt == 1 && bottle.getStatus() != BottleConstants.STATUS_OFFLINE) {
                recheckBottle(bottle);
            }
            if (reportCnt >= BottleConstants.REPORT_OFFLINE_THRESHOLD) {
                bottleMapper.auditStatus(dto.getTargetId(), bottle.getStatus(),
                        BottleConstants.STATUS_OFFLINE, "举报达到 3 次自动下线");
            }
            pickMapper.markActed(dto.getTargetId(), userId, 2);
        } else {
            DriftBottleReply reply = replyMapper.selectById(dto.getTargetId());
            if (reply == null || reply.getStatus() == 2) {
                throw new BusinessException("举报对象不存在或已隐藏");
            }
            replyMapper.incrementReportCnt(dto.getTargetId());
            int reportCnt = (reply.getReportCnt() == null ? 0 : reply.getReportCnt()) + 1;
            if (reportCnt == 1 && reply.getStatus() != 2) {
                recheckReply(reply);
            }
            if (reportCnt >= BottleConstants.REPORT_OFFLINE_THRESHOLD) {
                replyMapper.updateStatus(dto.getTargetId(), 2);
            }
        }
    }

    // ==================== 我的 ====================

    @Override
    public List<BottleVO> mine(Long userId) {
        ensureEnabled();
        List<BottleVO> list = bottleMapper.selectMine(userId);
        decorate(list, userId);
        return list;
    }

    @Override
    public List<BottleVO> replied(Long userId) {
        ensureEnabled();
        List<BottleVO> list = bottleMapper.selectRepliedByUser(userId);
        decorate(list, userId);
        for (BottleVO vo : list) {
            vo.setReplied(true);
        }
        return list;
    }

    // ==================== 后台 ====================

    @Override
    public PageResult<BottleVO> adminList(Integer status, String keyword, int pageNum, int pageSize) {
        int safePage = Math.max(1, pageNum);
        int safeSize = Math.min(Math.max(1, pageSize), 50);
        PageHelper.startPage(safePage, safeSize);
        List<BottleVO> rows = bottleMapper.selectAdminList(status,
                keyword == null ? null : keyword.trim());
        PageInfo<BottleVO> pageInfo = new PageInfo<>(rows);
        decorate(rows, null);
        for (BottleVO row : rows) {
            row.setMine(false);
            row.setCanReply(false);
            row.setModerationSourceDesc(moderationSourceDesc(row.getModerationSource()));
        }
        return PageResult.of(pageInfo.getTotal(), safePage, safeSize, rows);
    }

    @Override
    public List<BottleReplyVO> pendingReplies() {
        List<BottleReplyVO> list = replyMapper.selectPending();
        decorateReplies(list, null);
        return list;
    }

    @Override
    public List<BottleReportVO> pendingReports() {
        return reportMapper.selectPending();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminAudit(Long id, String action, String reason, LoginUserVO operator, String ip) {
        DriftBottle bottle = bottleMapper.selectByIdForUpdate(id);
        if (bottle == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "瓶子不存在");
        }
        int from = bottle.getStatus() == null ? 0 : bottle.getStatus();
        int target;
        String finalReason = reason;
        if ("approve".equals(action)) {
            if (from != BottleConstants.STATUS_PENDING) {
                throw new BusinessException("只有待审瓶子可以通过");
            }
            target = BottleConstants.STATUS_DRIFTING;
            finalReason = null;
        } else if ("reject".equals(action)) {
            if (from != BottleConstants.STATUS_PENDING) {
                throw new BusinessException("只有待审瓶子可以驳回");
            }
            if (finalReason == null || finalReason.trim().length() < 2) {
                throw new BusinessException("驳回需填写 2~100 字原因");
            }
            target = BottleConstants.STATUS_OFFLINE;
            finalReason = finalReason.trim();
        } else if ("offline".equals(action)) {
            if (from != BottleConstants.STATUS_DRIFTING && from != BottleConstants.STATUS_FULL) {
                throw new BusinessException("当前状态不能下线");
            }
            target = BottleConstants.STATUS_OFFLINE;
            finalReason = finalReason == null || finalReason.trim().isEmpty()
                    ? "管理员下线" : finalReason.trim();
        } else {
            throw new BusinessException("未知操作");
        }
        if (bottleMapper.auditStatus(id, from, target, finalReason) == 0) {
            throw new BusinessException("状态已变化，请刷新后重试");
        }
        operationLogService.record("漂流瓶", action, id,
                "漂流瓶审核：" + action, operator, ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminReply(Long id, String action) {
        DriftBottleReply reply = replyMapper.selectById(id);
        if (reply == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "回应不存在");
        }
        if ("show".equals(action)) {
            replyMapper.updateStatus(id, 1);
        } else if ("hide".equals(action)) {
            replyMapper.updateStatus(id, 2);
        } else {
            throw new BusinessException("未知操作");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminReport(Long reportId, LoginUserVO operator, String ip) {
        DriftBottleReport report = reportMapper.selectById(reportId);
        if (report == null || report.getHandled() != null && report.getHandled() == 1) {
            throw new BusinessException("举报不存在或已处理");
        }
        if (report.getTargetType() == DriftBottleReport.TARGET_BOTTLE) {
            DriftBottle bottle = bottleMapper.selectById(report.getTargetId());
            if (bottle != null && bottle.getStatus() != BottleConstants.STATUS_OFFLINE) {
                bottleMapper.auditStatus(bottle.getId(), bottle.getStatus(),
                        BottleConstants.STATUS_OFFLINE, "举报处理：内容违规");
            }
        } else {
            replyMapper.updateStatus(report.getTargetId(), 2);
        }
        reportMapper.markHandled(reportId);
        operationLogService.record("漂流瓶", "report", reportId,
                "举报成立，目标已隐藏", operator, ip);
    }

    @Override
    public int expire() {
        LocalDateTime now = LocalDateTime.now();
        int expired = bottleMapper.closeExpired(now);
        int cleared = bottleMapper.clearExpiredContent(now.minusDays(30));
        if (expired > 0 || cleared > 0) {
            log.info("漂流瓶过期处理：过期 {} 条，清理正文 {} 条", expired, cleared);
        }
        return expired + cleared;
    }

    // ==================== 出参组装 ====================

    private void decorate(List<BottleVO> list, Long viewerId) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> ids = new HashSet<>();
        for (BottleVO vo : list) {
            ids.add(vo.getId());
        }
        Map<Long, List<TagVO>> tagMap = tagService.tagsOfTargets(
                BottleConstants.TARGET_TYPE_BOTTLE, ids);
        for (BottleVO vo : list) {
            decorateOne(vo, viewerId);
            vo.setTags(tagMap.getOrDefault(vo.getId(), new ArrayList<>()));
        }
    }

    private void decorateOne(BottleVO vo, Long viewerId) {
        vo.setTypeDesc(typeDesc(vo.getType()));
        vo.setStatusDesc(statusDesc(vo.getStatus()));
        vo.setAgeDesc(ageDesc(vo.getCreateTime()));
        vo.setAuthorLabel(vo.getCanteenName() == null || vo.getCanteenName().isEmpty()
                ? "同校同学" : vo.getCanteenName() + "的同学");
        boolean mine = viewerId != null && viewerId.equals(vo.getUserId());
        vo.setMine(mine);
        if (viewerId != null) {
            Integer acted = vo.getPickActed();
            vo.setReplied(acted != null && acted == 1);
            vo.setReported(acted != null && acted == 2);
        }
        vo.setCanReply(vo.getStatus() != null
                && vo.getStatus() == BottleConstants.STATUS_DRIFTING && !mine
                && (vo.getPickActed() == null || vo.getPickActed() == 0));
    }

    private void decorateReplies(List<BottleReplyVO> replies, Long viewerId) {
        if (replies == null) {
            return;
        }
        for (BottleReplyVO reply : replies) {
            reply.setStatusDesc(replyStatusDesc(reply.getStatus()));
            reply.setModerationSourceDesc(moderationSourceDesc(reply.getModerationSource()));
            reply.setAgeDesc(ageDesc(reply.getCreateTime()));
            reply.setAuthorLabel("同校同学");
            reply.setMine(viewerId != null && viewerId.equals(reply.getUserId()));
        }
    }

    private void recheckBottle(DriftBottle bottle) {
        ModerationResult result = moderationService.moderate(
                ModerationTargetType.BOTTLE, bottle.getUserId(), bottle.getContent(),
                bottle.getDishId(), bottle.getStallId());
        bottleMapper.updateRisk(bottle.getId(), result.getScore(), ModerationSource.AUTO.getCode());
        moderationService.record(ModerationTargetType.BOTTLE, bottle.getId(), bottle.getUserId(),
                bottle.getContent(), result, ModerationSource.AUTO);
        if (result.getDecision() == ModerationDecision.REJECT) {
            bottleMapper.auditStatus(bottle.getId(), bottle.getStatus(),
                    BottleConstants.STATUS_OFFLINE, "首次举报复判：内容违规");
        }
    }

    private void recheckReply(DriftBottleReply reply) {
        ModerationResult result = moderationService.moderate(
                ModerationTargetType.BOTTLE_REPLY, reply.getUserId(), reply.getContent(),
                reply.getDishId(), null);
        replyMapper.updateRisk(reply.getId(), result.getScore(), ModerationSource.AUTO.getCode());
        moderationService.record(ModerationTargetType.BOTTLE_REPLY, reply.getId(), reply.getUserId(),
                reply.getContent(), result, ModerationSource.AUTO);
        if (result.getDecision() == ModerationDecision.REJECT) {
            replyMapper.updateStatus(reply.getId(), 2);
        }
    }

    private int bottleStatus(ModerationDecision decision) {
        if (decision == ModerationDecision.PASS) {
            return BottleConstants.STATUS_DRIFTING;
        }
        if (decision == ModerationDecision.REJECT) {
            return BottleConstants.STATUS_OFFLINE;
        }
        return BottleConstants.STATUS_PENDING;
    }

    private int replyStatus(ModerationDecision decision) {
        if (decision == ModerationDecision.PASS) {
            return 1;
        }
        if (decision == ModerationDecision.REJECT) {
            return 2;
        }
        return 0;
    }

    private void notify(Long userId, String title, String content, Long refId) {
        try {
            userNoticeService.send(userId, 4, title, content, refId);
        } catch (Exception e) {
            log.warn("漂流瓶站内信写入失败 userId={}, refId={}", userId, refId, e);
        }
    }

    private String checkContent(String raw, int max) {
        String content = raw == null ? "" : raw.trim();
        if (content.isEmpty()) {
            throw new BusinessException("写点什么再投瓶吧");
        }
        if (content.length() > max) {
            throw new BusinessException("内容不能超过 " + max + " 字");
        }
        return content;
    }

    private String moderationSourceDesc(Integer source) {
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

    private void ensureEnabled() {
        if (!enabled) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "漂流瓶暂时关闭");
        }
    }

    private String typeDesc(Integer type) {
        return type != null && type >= 1 && type < BottleConstants.TYPE_LABELS.length
                ? BottleConstants.TYPE_LABELS[type] : "";
    }

    private String statusDesc(Integer status) {
        return status != null && status >= 0 && status < BottleConstants.STATUS_LABELS.length
                ? BottleConstants.STATUS_LABELS[status] : "";
    }

    private String replyStatusDesc(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 0:
                return "待审核";
            case 1:
                return "已展示";
            case 2:
                return "已隐藏";
            default:
                return "";
        }
    }

    private String ageDesc(LocalDateTime time) {
        if (time == null) {
            return "";
        }
        Duration duration = Duration.between(time, LocalDateTime.now());
        long minutes = duration.toMinutes();
        if (minutes < 1) {
            return "刚刚";
        }
        if (minutes < 60) {
            return minutes + " 分钟前";
        }
        long hours = duration.toHours();
        if (hours < 24) {
            return hours + " 小时前";
        }
        long days = duration.toDays();
        if (days < 7) {
            return days + " 天前";
        }
        return time.format(DATE_FMT);
    }
}
