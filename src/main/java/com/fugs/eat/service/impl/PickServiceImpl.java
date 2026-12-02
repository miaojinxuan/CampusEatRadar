package com.fugs.eat.service.impl;

import com.fugs.eat.algorithm.PickDiversity;
import com.fugs.eat.algorithm.PickType;
import com.fugs.eat.algorithm.WeightedRandom;
import com.fugs.eat.common.constant.BuddyConstants;
import com.fugs.eat.common.enums.MealTypeEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.PickDTO;
import com.fugs.eat.entity.PickLog;
import com.fugs.eat.mapper.DishMapper;
import com.fugs.eat.mapper.PickLogMapper;
import com.fugs.eat.service.PickService;
import com.fugs.eat.service.TasteProfileService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.PickCandidateVO;
import com.fugs.eat.vo.PickHistoryItem;
import com.fugs.eat.vo.PickResultVO;
import com.fugs.eat.vo.TodayPickVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 摇一摇服务。
 *
 * <p>候选过滤：排除 24 小时内已摇中、14 天内点过“不想吃”的菜品；
 * 结果为空时按“带排除 → 去排除 → 去价格上限”逐级降级，仍为空才提示换条件。</p>
 *
 * <p>结果形态：一餐组合。按餐次决定槽位（早餐主食+可选饮品；午晚餐主食+主菜+
 * 可选配菜/饮品；夜宵配菜+可选主食/饮品），再在每个槽位内做加权抽样。
 * 权重见 {@link #weight}，热度用对数压缩，避免高评价菜品垄断。</p>
 *
 * <p>一致性：reqId 幂等重放 + 唯一键兜底，前端重试拿到同一结果；
 * 限流为单机内存实现，多实例部署需换成 Redis 或网关限流。</p>
 */
@Service
public class PickServiceImpl implements PickService {

    private static final int DEDUPE_HOURS = 24;
    private static final int DISLIKE_DAYS = 14;
    private static final int EATEN_WINDOW_HOURS = 24;

    private static final String ROLE_STAPLE = BuddyConstants.DISH_ROLE_STAPLE;
    private static final String ROLE_MAIN = BuddyConstants.DISH_ROLE_MAIN;
    private static final String ROLE_SIDE = BuddyConstants.DISH_ROLE_SIDE;
    private static final String ROLE_DRINK = BuddyConstants.DISH_ROLE_DRINK;

    /** 单机固定窗口限流；多实例部署时要换成 Redis 或网关限流。 */
    private final Map<Long, long[]> rateWindows = new ConcurrentHashMap<>();

    @Autowired
    private PickLogMapper pickLogMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private TasteProfileService tasteProfileService;

    @Autowired
    private PickHistoryStore pickHistoryStore;

    @Value("${pick.rate-limit-per-minute:30}")
    private int rateLimitPerMinute;

    /**
     * 摇一次：先限流，再用 reqId 做幂等重放（前端重试/重复提交直接返回旧结果）。
     * 成功后写 pick_log 并累加被摇次数；并发重复插入由唯一键兜底，回读已有记录返回。
     * 落库与计数在同一事务内，避免“有结果没计数”或反之。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PickResultVO pick(PickDTO dto, LoginUserVO user) {
        if (!tryAcquire(user.getId())) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "摇得太快了，休息一下再来（每分钟最多 " + rateLimitPerMinute + " 次）");
        }

        String reqId = trimToNull(dto.getReqId());
        if (reqId == null) {
            reqId = UUID.randomUUID().toString();
        } else {
            PickResultVO existing = pickLogMapper.selectResultByReqId(user.getId(), reqId);
            if (existing != null) {
                decorate(existing);
                decorateCombo(existing);
                return existing;
            }
        }

        Integer mealType = dto.getMealType();
        if (mealType == null) {
            mealType = MealTypeEnum.guessByHour(LocalTime.now().getHour()).getCode();
        }
        if (MealTypeEnum.fromCode(mealType) == null) {
            throw new BusinessException("餐次不合法");
        }
        dto.setMealType(mealType);
        dto.setMethod(dto.getMethod() == null ? 1 : dto.getMethod());

        List<Long> excludeIds = new ArrayList<>();
        excludeIds.addAll(pickLogMapper.selectRecentDishIds(user.getId(), DEDUPE_HOURS));
        excludeIds.addAll(pickLogMapper.selectDislikedDishIds(user.getId(), DISLIKE_DAYS));

        // 候选集降级链：先去重 → 再去掉价格上限 → 仍为空就明确提示换条件
        List<PickCandidateVO> candidates = dishMapper.selectPickCandidates(dto, excludeIds);
        if (candidates.isEmpty()) {
            candidates = dishMapper.selectPickCandidates(dto, null);
        }
        if (candidates.isEmpty() && dto.getMaxPrice() != null) {
            dto.setMaxPrice(null);
            candidates = dishMapper.selectPickCandidates(dto, null);
        }
        if (candidates.isEmpty()) {
            throw new BusinessException("没有符合条件的菜品，换个食堂或预算再试一次");
        }

        int hour = LocalTime.now().getHour();
        List<PickHistoryItem> history = pickHistoryStore.recent(user.getId());
        List<PickCandidateVO> combo = chooseCombo(candidates, history, hour, mealType, dto.getMaxPrice());
        if (combo.isEmpty()) {
            throw new BusinessException("这次没摇出来，再点一次试试");
        }
        PickCandidateVO anchor = combo.get(0);

        PickLog log = new PickLog();
        log.setUserId(user.getId());
        log.setDishId(anchor.getId());
        log.setPickDate(LocalDate.now());
        log.setMealType(mealType);
        log.setMethod(dto.getMethod());
        log.setReqId(reqId);
        log.setComboIds(joinIds(combo, 1));

        try {
            pickLogMapper.insert(log);
        } catch (DuplicateKeyException e) {
            PickResultVO existing = pickLogMapper.selectResultByReqId(user.getId(), reqId);
            if (existing == null) {
                throw new BusinessException("请求重复，请重试");
            }
            decorate(existing);
            decorateCombo(existing);
            return existing;
        }

        dishMapper.increasePickCnt(anchor.getId());
        // 组合内每道菜都记入短期历史，避免下一摇立刻重复
        for (PickCandidateVO item : combo) {
            PickType type = PickDiversity.typeOf(item);
            pickHistoryStore.record(user.getId(), new PickHistoryItem(
                    type, item.getId(), item.getStallId(), mealType));
        }

        PickResultVO vo = new PickResultVO();
        vo.setPickId(log.getId());
        vo.setReqId(reqId);
        vo.setDishId(anchor.getId());
        vo.setName(anchor.getName());
        vo.setPrice(anchor.getPrice());
        vo.setImageUrl(anchor.getImageUrl());
        vo.setCanteenName(anchor.getCanteenName());
        vo.setStallName(anchor.getStallName());
        vo.setFloorNo(anchor.getFloorNo());
        vo.setBayesScore(anchor.getBayesScore());
        vo.setScoreCnt(anchor.getScoreCnt());
        vo.setRoleName(roleOf(anchor));
        vo.setMealType(mealType);
        vo.setPickDate(log.getPickDate().toString());
        vo.setCreateTime(LocalTime.now().withSecond(0).withNano(0).toString());
        vo.setEaten(0);
        vo.setFeedback(0);
        vo.setComboIds(log.getComboIds());
        fillCombo(vo, combo);
        vo.setReason(buildReason(vo, combo, mealType));
        decorate(vo);
        return vo;
    }

    /** 今日结果 + 连续摇饭天数，用于首页展示。 */
    @Override
    public TodayPickVO today(LoginUserVO user) {
        TodayPickVO vo = new TodayPickVO();
        vo.setDate(LocalDate.now().toString());
        vo.setStreak(streak(user));
        List<PickResultVO> items = pickLogMapper.selectToday(user.getId());
        for (PickResultVO item : items) {
            decorate(item);
            decorateCombo(item);
        }
        vo.setItems(items);
        return vo;
    }

    /**
     * 连续天数：从今天（今天未摇则从昨天）开始逐日回溯，遇到断档即停。
     */
    @Override
    public int streak(LoginUserVO user) {
        List<LocalDate> dates = pickLogMapper.selectPickDates(user.getId());
        if (dates == null || dates.isEmpty()) {
            return 0;
        }
        Set<LocalDate> picked = new HashSet<>(dates);
        LocalDate cursor = LocalDate.now();
        if (!picked.contains(cursor)) {
            cursor = cursor.minusDays(1);
        }
        int streak = 0;
        while (picked.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    /** 确认已吃：仅限本人记录，重复确认幂等；超过 24 小时不再允许，避免事后补签失真。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markEaten(Long pickId, LoginUserVO user) {
        PickLog log = pickLogMapper.selectById(pickId);
        if (log == null || !log.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "记录不存在");
        }
        if (log.getEaten() != null && log.getEaten() == 1) {
            return;
        }
        if (log.getCreateTime() != null
                && log.getCreateTime().isBefore(LocalDateTime.now().minusHours(EATEN_WINDOW_HOURS))) {
            throw new BusinessException("超过 24 小时，不能再确认");
        }
        pickLogMapper.markEaten(pickId, user.getId());
        tasteProfileService.markDirty(user.getId());
    }

    /** 反馈：仅支持 1/2 两种取值，只允许本人记录；允许覆盖，用户可改主意。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void feedback(Long pickId, Integer feedback, LoginUserVO user) {
        if (feedback == null || (feedback != 1 && feedback != 2)) {
            throw new BusinessException("反馈类型不合法");
        }
        PickLog log = pickLogMapper.selectById(pickId);
        if (log == null || !log.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "记录不存在");
        }
        pickLogMapper.updateFeedback(pickId, user.getId(), feedback);
    }

    /**
     * 一餐组合：按餐次给出槽位，槽位内加权抽样；同食堂优先、同档口降权、同菜不重复。
     * 必选槽位没有候选时自动跳过，保证任何筛选条件下都不空手。
     */
    private List<PickCandidateVO> chooseCombo(List<PickCandidateVO> candidates,
                                              List<PickHistoryItem> history, int hour,
                                              int mealType, BigDecimal maxPrice) {
        Map<String, List<PickCandidateVO>> groups = new LinkedHashMap<>();
        for (PickCandidateVO candidate : candidates) {
            groups.computeIfAbsent(roleOf(candidate), k -> new ArrayList<>()).add(candidate);
        }

        List<PickCandidateVO> picked = new ArrayList<>();
        Set<Long> usedIds = new HashSet<>();
        for (Slot slot : slotsFor(mealType)) {
            List<PickCandidateVO> pool = groups.get(slot.role);
            if (pool == null || pool.isEmpty()) {
                continue;
            }
            if (!slot.required && ThreadLocalRandom.current().nextDouble() >= slot.probability) {
                continue;
            }
            PickCandidateVO chosen = pickOne(pool, usedIds, picked, history);
            if (chosen != null) {
                picked.add(chosen);
                usedIds.add(chosen.getId());
            }
        }
        if (picked.isEmpty()) {
            PickCandidateVO fallback = WeightedRandom.pick(candidates, this::weight);
            if (fallback != null) {
                picked.add(fallback);
            }
        }
        trimToBudget(picked, maxPrice);
        return picked;
    }

    /**
     * 槽位内抽样：排除已选菜，同食堂 ×1.5，同档口 ×0.7，叠加历史衰减。
     */
    private PickCandidateVO pickOne(List<PickCandidateVO> pool, Set<Long> usedIds,
                                    List<PickCandidateVO> picked, List<PickHistoryItem> history) {
        List<PickCandidateVO> filtered = new ArrayList<>(pool.size());
        for (PickCandidateVO candidate : pool) {
            if (!usedIds.contains(candidate.getId())) {
                filtered.add(candidate);
            }
        }
        if (filtered.isEmpty()) {
            return null;
        }
        Long anchorCanteen = picked.isEmpty() ? null : picked.get(0).getCanteenId();
        Long anchorStall = picked.isEmpty() ? null : picked.get(0).getStallId();
        return WeightedRandom.pick(filtered, candidate -> {
            double value = weight(candidate) * PickDiversity.dishPenalty(candidate, history);
            if (anchorCanteen != null && anchorCanteen.equals(candidate.getCanteenId())) {
                value *= 1.5;
            }
            if (anchorStall != null && anchorStall.equals(candidate.getStallId())) {
                value *= 0.7;
            }
            return value;
        });
    }

    /** 餐次槽位：顺序即挑选顺序，也是超预算时的裁剪顺序（后面的先丢）。 */
    private List<Slot> slotsFor(int mealType) {
        if (mealType == MealTypeEnum.BREAKFAST.getCode()) {
            return Arrays.asList(
                    Slot.required(ROLE_STAPLE),
                    Slot.optional(ROLE_SIDE, 0.25),
                    Slot.optional(ROLE_DRINK, 0.45));
        }
        if (mealType == MealTypeEnum.NIGHT.getCode()) {
            return Arrays.asList(
                    Slot.required(ROLE_SIDE),
                    Slot.optional(ROLE_STAPLE, 0.70),
                    Slot.optional(ROLE_MAIN, 0.30),
                    Slot.optional(ROLE_DRINK, 0.40));
        }
        return Arrays.asList(
                Slot.required(ROLE_STAPLE),
                Slot.required(ROLE_MAIN),
                Slot.optional(ROLE_SIDE, 0.55),
                Slot.optional(ROLE_DRINK, 0.30));
    }

    /**
     * 权重 = 口碑质量 × 热度 × 新鲜度 × 价格系数。
     * 热度用对数压缩并封顶 1.6，避免评价数多的菜品垄断；新菜（评价&lt;3）轻微加成。
     */
    private double weight(PickCandidateVO candidate) {
        double score = candidate.getBayesScore() == null ? 0 : candidate.getBayesScore().doubleValue();
        int cnt = candidate.getScoreCnt() == null ? 0 : candidate.getScoreCnt();
        int picks = candidate.getPickCnt() == null ? 0 : candidate.getPickCnt();

        double quality = 0.5 + score / 5.0;
        double popularity = 1.0 + 0.15 * Math.log(1 + cnt) + 0.10 * Math.log(1 + picks);
        popularity = Math.min(popularity, 1.6);
        double freshness = cnt < 3 ? 1.15 : 1.0;

        double priceFactor = 1.0;
        if (candidate.getPrice() != null) {
            double price = candidate.getPrice().doubleValue();
            if (price <= 10) {
                priceFactor = 1.05;
            } else if (price >= 20) {
                priceFactor = 0.85;
            }
        }
        return quality * popularity * freshness * priceFactor;
    }

    /** 超预算时从组合尾部裁剪（先丢饮品/配菜，再丢主菜），至少保留一道。 */
    private void trimToBudget(List<PickCandidateVO> picked, BigDecimal maxPrice) {
        if (maxPrice == null) {
            return;
        }
        while (picked.size() > 1 && sumPrice(picked).compareTo(maxPrice) > 0) {
            picked.remove(picked.size() - 1);
        }
    }

    private BigDecimal sumPrice(List<PickCandidateVO> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (PickCandidateVO item : items) {
            if (item.getPrice() != null) {
                total = total.add(item.getPrice());
            }
        }
        return total;
    }

    /** 角色兜底：历史数据没回填到角色时，按档口分类猜一个，保证仍能参与搭配。 */
    private String roleOf(PickCandidateVO candidate) {
        String role = candidate.getDishRole();
        if (role != null && !role.trim().isEmpty()) {
            return role.trim();
        }
        String category = candidate.getStallCategory();
        if (category != null && (category.contains("饮品") || category.contains("奶茶"))) {
            return ROLE_DRINK;
        }
        return ROLE_MAIN;
    }

    private void fillCombo(PickResultVO vo, List<PickCandidateVO> combo) {
        List<PickResultVO> items = new ArrayList<>(combo.size());
        for (PickCandidateVO candidate : combo) {
            items.add(toItem(candidate));
        }
        vo.setCombo(items);
        vo.setTotalPrice(sumPrice(combo));
        vo.setComboText(comboText(items));
    }

    /** 今日食签回放组合：只有 id 列表时按 id 查菜名，anchor 放第一位。 */
    private void decorateCombo(PickResultVO vo) {
        List<PickResultVO> items = new ArrayList<>();
        PickResultVO anchor = new PickResultVO();
        anchor.setDishId(vo.getDishId());
        anchor.setName(vo.getName());
        anchor.setPrice(vo.getPrice());
        anchor.setRoleName(vo.getRoleName());
        anchor.setImageUrl(vo.getImageUrl());
        anchor.setCanteenName(vo.getCanteenName());
        anchor.setStallName(vo.getStallName());
        anchor.setFloorNo(vo.getFloorNo());
        items.add(anchor);

        BigDecimal total = vo.getPrice() == null ? BigDecimal.ZERO : vo.getPrice();
        List<Long> extraIds = parseIds(vo.getComboIds());
        if (!extraIds.isEmpty()) {
            for (PickCandidateVO candidate : dishMapper.selectPickCandidatesByIds(extraIds)) {
                items.add(toItem(candidate));
                if (candidate.getPrice() != null) {
                    total = total.add(candidate.getPrice());
                }
            }
        }
        vo.setCombo(items);
        vo.setTotalPrice(total);
        if (vo.getComboText() == null) {
            vo.setComboText(comboText(items));
        }
    }

    private PickResultVO toItem(PickCandidateVO candidate) {
        PickResultVO item = new PickResultVO();
        item.setDishId(candidate.getId());
        item.setName(candidate.getName());
        item.setPrice(candidate.getPrice());
        item.setImageUrl(candidate.getImageUrl());
        item.setCanteenName(candidate.getCanteenName());
        item.setStallName(candidate.getStallName());
        item.setFloorNo(candidate.getFloorNo());
        item.setRoleName(roleOf(candidate));
        return item;
    }

    private String comboText(List<PickResultVO> items) {
        StringBuilder sb = new StringBuilder();
        for (PickResultVO item : items) {
            if (item.getName() == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(" + ");
            }
            sb.append(item.getName());
        }
        return sb.toString();
    }

    private String buildReason(PickResultVO vo, List<PickCandidateVO> combo, int mealType) {
        MealTypeEnum type = MealTypeEnum.fromCode(mealType);
        StringBuilder sb = new StringBuilder();
        sb.append(type == null ? "这一餐" : type.getDesc()).append("搭配：").append(vo.getComboText());
        PickCandidateVO anchor = combo.get(0);
        if (anchor.getCanteenName() != null) {
            sb.append(" · ").append(anchor.getCanteenName());
        }
        sb.append(" · ¥").append(sumPrice(combo).setScale(2, RoundingMode.HALF_UP).toPlainString());
        return sb.toString();
    }

    /** 组合 id 串：跳过 anchor，只存搭配菜。 */
    private String joinIds(List<PickCandidateVO> combo, int fromIndex) {
        StringBuilder sb = new StringBuilder();
        for (int i = fromIndex; i < combo.size(); i++) {
            if (combo.get(i).getId() == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(combo.get(i).getId());
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private List<Long> parseIds(String value) {
        List<Long> ids = new ArrayList<>();
        if (value == null || value.trim().isEmpty()) {
            return ids;
        }
        for (String part : value.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                ids.add(Long.parseLong(trimmed));
            } catch (NumberFormatException ignored) {
                // 脏数据直接跳过，不影响展示
            }
        }
        return ids;
    }

    /** 补中文餐次与推荐理由；已有 reason（如历史记录回放）时不再覆盖。 */
    private void decorate(PickResultVO vo) {
        MealTypeEnum mealType = MealTypeEnum.fromCode(vo.getMealType());
        vo.setMealTypeDesc(mealType == null ? "" : mealType.getDesc());
        if (vo.getReason() == null) {
            StringBuilder reason = new StringBuilder();
            if (vo.getBayesScore() == null) {
                reason.append("还没人评价，今天替你先试试");
            } else {
                reason.append("口碑分 ").append(vo.getBayesScore());
                if (vo.getScoreCnt() != null && vo.getScoreCnt() > 0) {
                    reason.append(" · ").append(vo.getScoreCnt()).append(" 条评价");
                }
            }
            if (vo.getCanteenName() != null) {
                reason.append(" · ").append(vo.getCanteenName());
                if (vo.getFloorNo() != null) {
                    reason.append(" ").append(vo.getFloorNo()).append("F");
                }
            }
            vo.setReason(reason.toString());
        }
    }

    /**
     * 固定窗口限流：每用户每分钟计数，窗口按分钟对齐；
     * 对单个用户窗口对象加锁，保证读改写原子，不同用户之间互不阻塞。
     */
    private boolean tryAcquire(Long userId) {
        long minute = System.currentTimeMillis() / 60000L;
        long[] window = rateWindows.computeIfAbsent(userId, k -> new long[]{-1L, 0L});
        synchronized (window) {
            if (window[0] != minute) {
                window[0] = minute;
                window[1] = 0;
            }
            if (window[1] >= rateLimitPerMinute) {
                return false;
            }
            window[1]++;
            return true;
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** 餐盘槽位：required 表示必选，否则按 probability 概率加入。 */
    private static final class Slot {

        private final String role;
        private final boolean required;
        private final double probability;

        private Slot(String role, boolean required, double probability) {
            this.role = role;
            this.required = required;
            this.probability = probability;
        }

        static Slot required(String role) {
            return new Slot(role, true, 1.0);
        }

        static Slot optional(String role, double probability) {
            return new Slot(role, false, probability);
        }
    }
}
