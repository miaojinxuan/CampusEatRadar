package com.fugs.eat.service.impl;

import com.fugs.eat.algorithm.BuddyMatcher;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.common.constant.BuddyConstants;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.BuddyPostSaveDTO;
import com.fugs.eat.entity.BuddyApply;
import com.fugs.eat.entity.BuddyMessage;
import com.fugs.eat.entity.BuddyPost;
import com.fugs.eat.entity.Dish;
import com.fugs.eat.mapper.BuddyApplyMapper;
import com.fugs.eat.mapper.BuddyMessageMapper;
import com.fugs.eat.mapper.BuddyPostMapper;
import com.fugs.eat.mapper.DishMapper;
import com.fugs.eat.service.BuddyService;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.service.TagService;
import com.fugs.eat.service.TasteProfileService;
import com.fugs.eat.service.UserNoticeService;
import com.fugs.eat.vo.BuddyApplyVO;
import com.fugs.eat.vo.BuddyMessageVO;
import com.fugs.eat.vo.BuddyPostVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.TagVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 饭搭子服务：发布、列表匹配、详情、申请审批、站内信与后台审核。
 * <p>
 * 状态机：0 待审 → 1 招募中 →（满员）2 已满 → 3 已结束；0 → 4 驳回，1/2 → 4 下线。
 * 列表只放行 1 且未过期的帖子；匹配分见 {@link BuddyMatcher}，共同标签取
 * “当前用户发布/申请过的帖子标签”与目标帖子标签的交集。
 * <p>
 * 限流为单机固定窗口：发帖 3 次/天、申请 20 次/天、站内信 60 条/小时。
 */
@Service
public class BuddyServiceImpl implements BuddyService {

    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final long HOUR = 60L * 60 * 1000;
    private static final DateTimeFormatter MINUTE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final LocalCache<String, Integer> cache = new LocalCache<>();

    @Autowired
    private BuddyPostMapper postMapper;

    @Autowired
    private BuddyApplyMapper applyMapper;

    @Autowired
    private BuddyMessageMapper messageMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private TagService tagService;

    @Autowired
    private TasteProfileService tasteProfileService;

    @Autowired
    private UserNoticeService userNoticeService;

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 招募列表：先按筛选条件取候选（最多 200），在 Java 中算匹配分排序后分页。
     * 未登录用户按时间新鲜度与信用分排序，不算共同标签。
     */
    @Override
    public PageResult<BuddyPostVO> list(Long tagId, Integer activityType, String keyword,
                                        int pageNum, int pageSize, LoginUserVO viewer) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 12);
        String key = trimToNull(keyword);
        if (key != null && key.length() > 20) {
            key = key.substring(0, 20);
        }
        List<BuddyPostVO> rows = postMapper.selectRecruiting(tagId, activityType, key);
        List<BuddyPostVO> candidates = rows == null ? new ArrayList<>() : rows;

        Set<Long> viewerTags = new HashSet<>();
        Integer preferred = null;
        Long preferredDish = null;
        if (viewer != null) {
            List<Long> tagIds = postMapper.selectViewerTagIds(viewer.getId());
            if (tagIds != null) {
                viewerTags.addAll(tagIds);
            }
            preferred = postMapper.selectPreferredActivity(viewer.getId());
            preferredDish = postMapper.selectPreferredDish(viewer.getId());
        }
        Map<Long, List<TagVO>> tagMap = tagService.tagsOfTargets(
                BuddyConstants.TARGET_TYPE_BUDDY, idsOf(candidates));
        LocalDateTime now = LocalDateTime.now();
        for (BuddyPostVO vo : candidates) {
            decorate(vo);
            List<TagVO> tags = tagMap.getOrDefault(vo.getId(), Collections.emptyList());
            vo.setTags(tags);
            List<String> common = new ArrayList<>();
            for (TagVO tag : tags) {
                if (viewerTags.contains(tag.getId())) {
                    common.add(tag.getName());
                }
            }
            vo.setCommonTags(common);
            boolean sameActivity = preferred != null && preferred.equals(vo.getActivityType());
            boolean sameDish = preferredDish != null && preferredDish.equals(vo.getDishId());
            vo.setMatchScore(BuddyMatcher.score(common.size(), sameActivity, sameDish,
                    vo.getStartTime(), now, vo.getAuthorCredit() == null ? 0 : vo.getAuthorCredit()));
            vo.setOwner(viewer != null && viewer.getId().equals(vo.getUserId()));
        }
        candidates.sort((a, b) -> {
            int cmp = Double.compare(b.getMatchScore(), a.getMatchScore());
            if (cmp != 0) {
                return cmp;
            }
            if (a.getStartTime() == null && b.getStartTime() == null) {
                return 0;
            }
            if (a.getStartTime() == null) {
                return 1;
            }
            if (b.getStartTime() == null) {
                return -1;
            }
            return a.getStartTime().compareTo(b.getStartTime());
        });

        int total = candidates.size();
        int from = Math.min((safePageNum - 1) * safePageSize, total);
        int to = Math.min(from + safePageSize, total);
        return PageResult.of(total, safePageNum, safePageSize,
                new ArrayList<>(candidates.subList(from, to)));
    }

    /**
     * 发布搭子：登录 + 每天 3 条限流；标题 4~40、内容 10~500、人数 2~10、
     * 开始时间必须晚于当前时间；标签 3~5 个且必须启用。新帖一律 status=0 待审。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(BuddyPostSaveDTO dto, LoginUserVO user) {
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        int count = cache.increment("buddy:create:" + user.getId(), DAY);
        if (count > 3) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "今天发布的搭子已达上限（每天最多 3 条）");
        }
        if (dto == null) {
            throw new BusinessException("请填写搭子内容");
        }
        String title = require(dto.getTitle(), 4, 40, "标题");
        String content = require(dto.getContent(), 10, 500, "内容");
        String location = require(dto.getLocation(), 2, 40, "地点");
        int activityType = dto.getActivityType() == null ? 4 : dto.getActivityType();
        if (activityType < 1 || activityType > 4) {
            throw new BusinessException("请选择正确的活动类型");
        }
        int maxMembers = dto.getMaxMembers() == null ? 4 : dto.getMaxMembers();
        if (maxMembers < 2 || maxMembers > 10) {
            throw new BusinessException("人数需在 2~10 之间");
        }
        LocalDateTime startTime = parseTime(dto.getStartTime());
        LocalDateTime now = LocalDateTime.now();
        if (!startTime.isAfter(now)) {
            throw new BusinessException("开始时间需晚于当前时间");
        }
        if (startTime.isAfter(now.plusDays(60))) {
            throw new BusinessException("开始时间不能超过 60 天后");
        }
        List<Long> tagIds = distinct(dto.getTagIds());
        if (tagIds.size() < 3 || tagIds.size() > 5) {
            throw new BusinessException("请选择 3~5 个标签");
        }
        Long dishId = null;
        if (dto.getDishId() != null) {
            Dish dish = dishMapper.selectById(dto.getDishId());
            if (dish == null || (dish.getStatus() != null && dish.getStatus() == 0)) {
                throw new BusinessException("关联的菜品不存在或已下架");
            }
            dishId = dish.getId();
        }

        BuddyPost post = new BuddyPost();
        post.setUserId(user.getId());
        post.setDishId(dishId);
        post.setTitle(title);
        post.setContent(content);
        post.setActivityType(activityType);
        post.setLocation(location);
        post.setStartTime(startTime);
        post.setMaxMembers(maxMembers);
        post.setJoinedCount(1);
        post.setStatus(0);
        post.setExpireTime(startTime.plusHours(2));
        postMapper.insert(post);
        for (Long tagId : tagIds) {
            tagService.attach(tagId, BuddyConstants.TARGET_TYPE_BUDDY, post.getId());
        }
        return post.getId();
    }

    /**
     * 详情：仅招募中、作者本人或管理员可见；回填共同标签、申请状态与能否申请。
     */
    @Override
    public BuddyPostVO detail(Long id, LoginUserVO viewer) {
        BuddyPostVO vo = postMapper.selectDetail(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        boolean owner = viewer != null && viewer.getId().equals(vo.getUserId());
        boolean admin = viewer != null && "ADMIN".equals(viewer.getRole());
        if (vo.getStatus() == null || (vo.getStatus() != 1 && !owner && !admin)) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        decorate(vo);
        vo.setTags(tagService.tagsOf(BuddyConstants.TARGET_TYPE_BUDDY, id));
        vo.setOwner(owner);

        Set<Long> viewerTags = new HashSet<>();
        Integer preferred = null;
        Long preferredDish = null;
        if (viewer != null) {
            List<Long> ids = postMapper.selectViewerTagIds(viewer.getId());
            if (ids != null) {
                viewerTags.addAll(ids);
            }
            preferred = postMapper.selectPreferredActivity(viewer.getId());
            preferredDish = postMapper.selectPreferredDish(viewer.getId());
        }
        List<String> common = new ArrayList<>();
        for (TagVO tag : vo.getTags()) {
            if (viewerTags.contains(tag.getId())) {
                common.add(tag.getName());
            }
        }
        vo.setCommonTags(common);
        boolean sameActivity = preferred != null && preferred.equals(vo.getActivityType());
        boolean sameDish = preferredDish != null && preferredDish.equals(vo.getDishId());
        vo.setMatchScore(BuddyMatcher.score(common.size(), sameActivity, sameDish,
                vo.getStartTime(), LocalDateTime.now(),
                vo.getAuthorCredit() == null ? 0 : vo.getAuthorCredit()));

        BuddyApply mine = viewer == null ? null
                : applyMapper.selectByPostAndUser(id, viewer.getId());
        vo.setMyApplyStatus(mine == null ? null : mine.getStatus());
        vo.setCanMessage(viewer != null && (owner
                || applyMapper.countApproved(id, viewer.getId()) > 0));
        boolean notExpired = vo.getExpireTime() != null && vo.getExpireTime().isAfter(LocalDateTime.now());
        boolean hasRoom = vo.getJoinedCount() != null && vo.getMaxMembers() != null
                && vo.getJoinedCount() < vo.getMaxMembers();
        vo.setCanApply(viewer != null && !owner && vo.getStatus() == 1
                && notExpired && hasRoom && mine == null);
        return vo;
    }

    /** 我发布的全部状态帖子，带标签。 */
    @Override
    public List<BuddyPostVO> mine(Long userId) {
        List<BuddyPostVO> rows = postMapper.selectMine(userId);
        return decorateList(rows);
    }

    /** 我申请过的帖子（含待审/通过/拒绝），带 myApplyStatus 与标签。 */
    @Override
    public List<BuddyPostVO> applied(Long userId) {
        List<BuddyPostVO> rows = postMapper.selectApplied(userId);
        return decorateList(rows);
    }

    /**
     * 申请加入：登录 + 每天 20 次限流；帖子必须招募中、未过期、未满员且不是本人；
     * uk(post_id, user_id) 保证一人一条，重复提交转成友好提示并通知发起人。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void apply(Long postId, String message, LoginUserVO user) {
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        int count = cache.increment("buddy:apply:" + user.getId(), DAY);
        if (count > 20) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "今天申请次数已达上限（每天最多 20 次）");
        }
        BuddyPost post = requireOpenPost(postId);
        if (post.getUserId().equals(user.getId())) {
            throw new BusinessException("不能申请自己发布的搭子");
        }
        if (post.getJoinedCount() >= post.getMaxMembers()) {
            throw new BusinessException("人数已满，看看别的搭子吧");
        }
        BuddyApply existing = applyMapper.selectByPostAndUser(postId, user.getId());
        if (existing != null) {
            throw new BusinessException("你已经申请过了，请等待发起人处理");
        }
        BuddyApply apply = new BuddyApply();
        apply.setPostId(postId);
        apply.setUserId(user.getId());
        apply.setMessage(cut(trimToNull(message), 200));
        apply.setStatus(0);
        try {
            applyMapper.insert(apply);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("你已经申请过了，请等待发起人处理");
        }
        userNoticeService.send(post.getUserId(), 4, "新的搭子申请",
                user.getNickname() + " 申请加入「" + post.getTitle() + "」，请到详情页处理。", postId);
    }

    /**
     * 审批申请：仅发起人可操作；CAS 更新 0→1/2，通过后人数 +1，满员自动置“已满”。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditApply(Long postId, Long applyId, boolean approve, LoginUserVO user) {
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        BuddyPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "搭子不存在");
        }
        if (!post.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只有发起人可以处理申请");
        }
        BuddyApply apply = applyMapper.selectById(applyId);
        if (apply == null || !postId.equals(apply.getPostId())) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "申请不存在");
        }
        int target = approve ? 1 : 2;
        if (applyMapper.audit(applyId, 0, target) == 0) {
            throw new BusinessException("该申请已处理，请刷新");
        }
        if (approve) {
            postMapper.incrJoined(postId);
            postMapper.markFull(postId);
            tasteProfileService.markDirty(apply.getUserId());
            userNoticeService.send(apply.getUserId(), 4, "搭子申请已通过",
                    "你已加入「" + post.getTitle() + "」，现在可以在详情页和发起人互发站内信。", postId);
        } else {
            userNoticeService.send(apply.getUserId(), 4, "搭子申请未通过",
                    "很遗憾，你申请加入的「" + post.getTitle() + "」未通过。", postId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(Long postId, LoginUserVO user) {
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        BuddyPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "搭子不存在");
        }
        if (!post.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只有发起人可以关闭");
        }
        if (postMapper.closeByOwner(postId, user.getId()) == 0) {
            throw new BusinessException("当前状态不能关闭");
        }
    }

    /** 作者看全部申请，其他登录用户只看自己的申请。 */
    @Override
    public List<BuddyApplyVO> applies(Long postId, LoginUserVO viewer) {
        if (viewer == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        BuddyPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "搭子不存在");
        }
        List<BuddyApplyVO> rows = applyMapper.selectByPost(postId);
        List<BuddyApplyVO> result = new ArrayList<>();
        boolean owner = post.getUserId().equals(viewer.getId());
        for (BuddyApplyVO row : rows) {
            if (owner || viewer.getId().equals(row.getUserId())) {
                row.setStatusDesc(BuddyConstants.applyStatusDesc(row.getStatus()));
                result.add(row);
            }
        }
        return result;
    }

    /**
     * 会话读取：仅发起人与已通过成员；读取时把发给自己的消息标记为已读。
     */
    @Override
    public List<BuddyMessageVO> messages(Long postId, LoginUserVO user) {
        BuddyPost post = requireParticipant(postId, user);
        messageMapper.markRead(postId, user.getId());
        List<BuddyMessageVO> rows = messageMapper.selectByPost(post.getId());
        for (BuddyMessageVO row : rows) {
            row.setMine(user.getId().equals(row.getFromUserId()));
        }
        return rows;
    }

    /**
     * 发送站内信：发送者与接收者都必须是该搭子的参与者（发起人或已通过成员），
     * 每人每小时最多 60 条。仅落站内信，不收集任何外部联系方式。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendMessage(Long postId, Long toUserId, String content, LoginUserVO user) {
        BuddyPost post = requireParticipant(postId, user);
        if (toUserId == null || toUserId.equals(user.getId())) {
            throw new BusinessException("请选择接收人");
        }
        boolean toValid = toUserId.equals(post.getUserId())
                || applyMapper.countApproved(postId, toUserId) > 0;
        if (!toValid) {
            throw new BusinessException("对方不在这个搭子里");
        }
        int count = cache.increment("buddy:msg:" + user.getId(), HOUR);
        if (count > 60) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(), "发消息太频繁，请稍后再试");
        }
        String text = trimToNull(content);
        if (text == null || text.length() > 300) {
            throw new BusinessException("消息需为 1~300 个字");
        }
        BuddyMessage message = new BuddyMessage();
        message.setPostId(postId);
        message.setFromUserId(user.getId());
        message.setToUserId(toUserId);
        message.setContent(text);
        messageMapper.insert(message);
        userNoticeService.send(toUserId, 4, "搭子新消息",
                "「" + post.getTitle() + "」里有一条新消息，回详情页查看。", postId);
    }

    @Override
    public PageResult<BuddyPostVO> adminList(Integer status, int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 20);
        PageHelper.startPage(safePageNum, safePageSize);
        List<BuddyPostVO> rows = postMapper.selectAdminPage(status);
        PageInfo<BuddyPostVO> pageInfo = new PageInfo<>(rows);
        return PageResult.of(pageInfo.getTotal(), safePageNum, safePageSize, decorateList(rows));
    }

    /**
     * 后台审核：approve 0→1；reject 0→4（需 2~100 字原因）；offline 1/2→4。
     * 通过/驳回给发起人发站内信，所有动作写操作日志。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminAudit(Long id, String action, String reason, LoginUserVO operator, String ip) {
        BuddyPost post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "搭子不存在");
        }
        int updated;
        if ("approve".equals(action)) {
            updated = postMapper.updateStatus(id, 0, 1, null);
            if (updated > 0) {
                tasteProfileService.markDirty(post.getUserId());
                userNoticeService.send(post.getUserId(), 4, "搭子已发布",
                        "你发布的「" + post.getTitle() + "」已通过审核，现在可以在列表中被看到。", id);
            }
        } else if ("reject".equals(action)) {
            String text = reason == null ? "" : reason.trim();
            if (text.length() < 2 || text.length() > 100) {
                throw new BusinessException("请填写 2~100 字的驳回原因");
            }
            updated = postMapper.updateStatus(id, 0, 4, text);
            if (updated > 0) {
                userNoticeService.send(post.getUserId(), 4, "搭子未通过",
                        "你发布的「" + post.getTitle() + "」未通过：" + text, id);
            }
        } else if ("offline".equals(action)) {
            Integer from = post.getStatus();
            if (from == null || (from != 1 && from != 2)) {
                throw new BusinessException("当前状态不能下线");
            }
            updated = postMapper.updateStatus(id, from, 4, reason);
        } else {
            throw new BusinessException("处理动作不合法");
        }
        if (updated == 0) {
            throw new BusinessException("该搭子状态已变化，请刷新后重试");
        }
        operationLogService.record("搭子", action, id, post.getTitle(), operator, ip);
    }

    @Override
    public int closeExpired() {
        return postMapper.closeExpired();
    }

    @Override
    public int countPending() {
        return postMapper.countPending();
    }

    /** 校验帖子处于可申请状态：存在、招募中、未过期。 */
    private BuddyPost requireOpenPost(Long postId) {
        if (postId == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "搭子不存在");
        }
        BuddyPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "搭子不存在");
        }
        if (post.getStatus() == null || post.getStatus() != 1) {
            throw new BusinessException("这个搭子已停止招募");
        }
        if (post.getExpireTime() == null || !post.getExpireTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("这个搭子已结束");
        }
        return post;
    }

    /** 会话参与者校验：发起人或已通过成员，否则 403。 */
    private BuddyPost requireParticipant(Long postId, LoginUserVO user) {
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        BuddyPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "搭子不存在");
        }
        boolean owner = post.getUserId().equals(user.getId());
        boolean approved = applyMapper.countApproved(postId, user.getId()) > 0;
        if (!owner && !approved) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只有发起人和已通过成员可以查看会话");
        }
        return post;
    }

    private List<BuddyPostVO> decorateList(List<BuddyPostVO> rows) {
        if (rows == null) {
            return new ArrayList<>();
        }
        Map<Long, List<TagVO>> tagMap = tagService.tagsOfTargets(
                BuddyConstants.TARGET_TYPE_BUDDY, idsOf(rows));
        for (BuddyPostVO row : rows) {
            decorate(row);
            row.setTags(tagMap.getOrDefault(row.getId(), Collections.emptyList()));
        }
        return rows;
    }

    private void decorate(BuddyPostVO vo) {
        if (vo == null) {
            return;
        }
        vo.setActivityDesc(BuddyConstants.activityDesc(vo.getActivityType()));
        vo.setStatusDesc(BuddyConstants.postStatusDesc(vo.getStatus()));
    }

    private List<Long> idsOf(List<BuddyPostVO> rows) {
        List<Long> ids = new ArrayList<>();
        for (BuddyPostVO row : rows) {
            if (row.getId() != null) {
                ids.add(row.getId());
            }
        }
        return ids;
    }

    private List<Long> distinct(List<Long> tagIds) {
        Set<Long> set = new LinkedHashSet<>();
        if (tagIds != null) {
            for (Long id : tagIds) {
                if (id != null) {
                    set.add(id);
                }
            }
        }
        return new ArrayList<>(set);
    }

    private LocalDateTime parseTime(String raw) {
        String value = trimToNull(raw);
        if (value == null) {
            throw new BusinessException("请选择开始时间");
        }
        try {
            return LocalDateTime.parse(value, MINUTE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new BusinessException("开始时间格式不正确");
        }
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

    private String cut(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }
}
