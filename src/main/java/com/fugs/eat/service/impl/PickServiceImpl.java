package com.fugs.eat.service.impl;

import com.fugs.eat.algorithm.PickDiversity;
import com.fugs.eat.algorithm.PickType;
import com.fugs.eat.algorithm.WeightedRandom;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 摇一摇服务。
 *
 * <p>候选过滤：排除 24 小时内已摇中、14 天内点过“不想吃”的菜品；
 * 结果为空时按“带排除 → 去排除 → 去价格上限”逐级降级，仍为空才提示换条件。</p>
 *
 * <p>选择算法：{@link WeightedRandom} 按口碑分与评价数加权，详见 {@link #weight}。</p>
 *
 * <p>一致性：reqId 幂等重放 + 唯一键兜底，前端重试拿到同一结果；
 * 限流为单机内存实现，多实例部署需换成 Redis 或网关限流。</p>
 */
@Service
public class PickServiceImpl implements PickService {

    private static final int DEDUPE_HOURS = 24;
    private static final int DISLIKE_DAYS = 14;
    private static final int EATEN_WINDOW_HOURS = 24;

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
        List<PickCandidateVO> diversified = PickDiversity.hardFilter(candidates, history);
        PickCandidateVO chosen = choose(diversified, history, hour);
        if (chosen == null) {
            chosen = WeightedRandom.pick(candidates, this::weight);
        }
        if (chosen == null) {
            throw new BusinessException("这次没摇出来，再点一次试试");
        }

        PickLog log = new PickLog();
        log.setUserId(user.getId());
        log.setDishId(chosen.getId());
        log.setPickDate(LocalDate.now());
        log.setMealType(mealType);
        log.setMethod(dto.getMethod());
        log.setReqId(reqId);

        try {
            pickLogMapper.insert(log);
        } catch (DuplicateKeyException e) {
            PickResultVO existing = pickLogMapper.selectResultByReqId(user.getId(), reqId);
            if (existing == null) {
                throw new BusinessException("请求重复，请重试");
            }
            decorate(existing);
            return existing;
        }

        dishMapper.increasePickCnt(chosen.getId());
        PickType chosenType = PickDiversity.typeOf(chosen);
        pickHistoryStore.record(user.getId(), new PickHistoryItem(
                chosenType, chosen.getId(), chosen.getStallId(), mealType));

        PickResultVO vo = new PickResultVO();
        vo.setPickId(log.getId());
        vo.setReqId(reqId);
        vo.setDishId(chosen.getId());
        vo.setName(chosen.getName());
        vo.setPrice(chosen.getPrice());
        vo.setImageUrl(chosen.getImageUrl());
        vo.setCanteenName(chosen.getCanteenName());
        vo.setStallName(chosen.getStallName());
        vo.setFloorNo(chosen.getFloorNo());
        vo.setBayesScore(chosen.getBayesScore());
        vo.setScoreCnt(chosen.getScoreCnt());
        vo.setMealType(mealType);
        vo.setPickDate(log.getPickDate().toString());
        vo.setCreateTime(LocalTime.now().withSecond(0).withNano(0).toString());
        vo.setEaten(0);
        vo.setFeedback(0);
        decorate(vo);
        if (!history.isEmpty() && history.get(0).getType() != chosenType) {
            vo.setReason("刚摇过" + history.get(0).getType().getLabel()
                    + "，这次换" + chosenType.getLabel() + " · " + vo.getReason());
        }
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
     * 先按类型轮盘选大类，再在大类内按菜品权重选具体菜。
     * 类型权重取该类型内最高菜品权重，避免菜多的类型天然垄断。
     */
    private PickCandidateVO choose(List<PickCandidateVO> candidates,
                                   List<PickHistoryItem> history, int hour) {
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }
        Map<PickType, List<PickCandidateVO>> groups = new LinkedHashMap<>();
        for (PickCandidateVO candidate : candidates) {
            groups.computeIfAbsent(PickDiversity.typeOf(candidate), k -> new ArrayList<>()).add(candidate);
        }
        List<PickType> types = new ArrayList<>(groups.keySet());
        PickType chosenType = WeightedRandom.pick(types, type -> {
            double max = 0;
            for (PickCandidateVO candidate : groups.get(type)) {
                max = Math.max(max, weight(candidate));
            }
            return max * PickDiversity.typePenalty(type, history, hour);
        });
        if (chosenType == null) {
            return null;
        }
        List<PickCandidateVO> pool = groups.get(chosenType);
        return WeightedRandom.pick(pool,
                candidate -> weight(candidate) * PickDiversity.dishPenalty(candidate, history));
    }

    /**
     * 权重 = (0.3 + 口碑分 / 5) × (1 + 0.2 × ln(1 + 评价数))。
     * 0.3 基数保证零评价菜品仍有机会被摇中；对数项让评价多的菜品略占优但不会垄断。
     * 口碑分为空时按 0 处理。
     */
    private double weight(PickCandidateVO candidate) {
        double score = candidate.getBayesScore() == null ? 0 : candidate.getBayesScore().doubleValue();
        int cnt = candidate.getScoreCnt() == null ? 0 : candidate.getScoreCnt();
        return (0.3 + score / 5.0) * (1 + 0.2 * Math.log(1 + cnt));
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
            reason.append(" · 今天还没吃过");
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
}
