package com.fugs.eat.service.highlight;

import com.fugs.eat.algorithm.CalendarStreakFunction;
import com.fugs.eat.algorithm.WrappedAggregateFunction;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.entity.UserNutritionProfile;
import com.fugs.eat.entity.UserTasteProfile;
import com.fugs.eat.mapper.HighlightMapper;
import com.fugs.eat.mapper.UserNutritionProfileMapper;
import com.fugs.eat.mapper.UserTasteProfileMapper;
import com.fugs.eat.vo.ActivityDayRowVO;
import com.fugs.eat.vo.WrappedSummaryVO;
import com.fugs.eat.vo.WrappedTopCanteenVO;
import com.fugs.eat.vo.WrappedTopDishVO;
import com.fugs.eat.vo.WrappedVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 干饭 Wrapped：把区间内的记餐、评价、摇中与收藏汇总成一份可滑动的报告。
 *
 * <p>只读本人数据，不建快照表；日均、达标率与样本量判断走
 * {@link WrappedAggregateFunction}，连续天数复用 {@link CalendarStreakFunction}。
 * 默认最近 30 天，结果缓存 5 分钟。</p>
 */
@Service
public class WrappedService {

    private static final int DEFAULT_DAYS = 30;
    private static final int MAX_RANGE_DAYS = 366;
    private static final int TOP_LIMIT = 3;

    private static final LocalCache<String, WrappedVO> CACHE = new LocalCache<>();

    @Autowired
    private HighlightMapper highlightMapper;

    @Autowired
    private UserTasteProfileMapper tasteProfileMapper;

    @Autowired
    private UserNutritionProfileMapper nutritionProfileMapper;

    @Value("${highlight.wrapped.enabled:true}")
    private boolean enabled;

    @Value("${highlight.wrapped.cache-seconds:300}")
    private long cacheSeconds;

    /** 生成报告；from/to 非法或缺失时回落到最近 30 天。 */
    public WrappedVO wrapped(Long userId, String from, String to) {
        if (!enabled || userId == null) {
            return empty( LocalDate.now().minusDays(DEFAULT_DAYS - 1L), LocalDate.now());
        }
        LocalDate end = parseDate(to, LocalDate.now());
        LocalDate start = parseDate(from, end.minusDays(DEFAULT_DAYS - 1L));
        if (start.isAfter(end)) {
            LocalDate tmp = start;
            start = end;
            end = tmp;
        }
        if (WrappedAggregateFunction.daysBetween(start, end) > MAX_RANGE_DAYS) {
            start = end.minusDays(MAX_RANGE_DAYS - 1L);
        }

        String cacheKey = "hl:wrapped:" + userId + ":" + start + ":" + end;
        WrappedVO cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        String startText = start.toString();
        String endText = end.toString();
        WrappedSummaryVO summary = highlightMapper.selectWrappedSummary(userId, startText, endText);
        if (summary == null) {
            summary = new WrappedSummaryVO();
        }
        List<WrappedTopDishVO> topDishes =
                nullToEmpty(highlightMapper.selectWrappedTopDishes(userId, startText, endText, TOP_LIMIT));
        List<WrappedTopCanteenVO> topCanteens =
                nullToEmpty(highlightMapper.selectWrappedTopCanteens(userId, startText, endText, TOP_LIMIT));

        Set<LocalDate> activeDates = new HashSet<>();
        for (ActivityDayRowVO row : highlightMapper.selectActivityDays(userId, startText, endText)) {
            LocalDate date = parseDate(row.getDate(), null);
            if (date != null) {
                activeDates.add(date);
            }
        }

        int days = WrappedAggregateFunction.daysBetween(start, end);
        int mealCount = value(summary.getMealCnt());
        int avgCalories = WrappedAggregateFunction.dailyAverage(value(summary.getCalories()), days);
        int avgProtein = WrappedAggregateFunction.dailyAverage(proteinValue(summary.getProtein()), days);

        UserNutritionProfile nutrition = nutritionProfileMapper.selectByUserId(userId);
        int calorieTarget = nutrition == null || nutrition.getTargetCalories() == null
                ? 0 : nutrition.getTargetCalories();
        int proteinTarget = nutrition == null || nutrition.getTargetProtein() == null
                ? 0 : nutrition.getTargetProtein().setScale(0, RoundingMode.HALF_UP).intValue();

        UserTasteProfile profile = tasteProfileMapper.selectByUserId(userId);
        String personaName = profile == null || isBlank(profile.getPersonaName())
                ? "干饭新星" : profile.getPersonaName();

        WrappedVO vo = new WrappedVO();
        vo.setFrom(startText);
        vo.setTo(endText);
        vo.setLowSample(WrappedAggregateFunction.lowSample(mealCount));
        vo.setMealCount(mealCount);
        vo.setDishKinds(value(summary.getDishKinds()));
        vo.setReviewCount(value(summary.getReviewCnt()));
        vo.setFavoriteCount(value(summary.getFavoriteCnt()));
        vo.setPickCount(value(summary.getPickCnt()));
        vo.setEatenCount(value(summary.getEatenCnt()));
        vo.setLateNightCount(value(summary.getLateNightCnt()));
        vo.setLatestMeal(summary.getLatestMeal());
        vo.setAvgCalories(avgCalories);
        vo.setAvgProtein(avgProtein);
        vo.setCalorieTarget(calorieTarget);
        vo.setProteinTarget(proteinTarget);
        vo.setCalorieRate(WrappedAggregateFunction.percentOf(avgCalories, calorieTarget));
        vo.setProteinRate(WrappedAggregateFunction.percentOf(avgProtein, proteinTarget));
        vo.setEstimatedCost(summary.getCost() == null
                ? BigDecimal.ZERO : summary.getCost().setScale(2, RoundingMode.HALF_UP));
        vo.setReviewAvg(summary.getReviewAvg() == null
                ? BigDecimal.ZERO : summary.getReviewAvg().setScale(1, RoundingMode.HALF_UP));

        // 历史区间用区间终点作为“今天”，避免当前连续天数被误判为 0
        LocalDate streakRef = end.isBefore(LocalDate.now()) ? end : LocalDate.now();
        vo.setCurrentStreak(CalendarStreakFunction.currentStreak(activeDates, streakRef));
        vo.setLongestStreak(CalendarStreakFunction.longestStreak(activeDates));
        vo.setPersonaName(personaName);
        vo.setTopDishes(topDishes);
        vo.setTopCanteens(topCanteens);

        CACHE.put(cacheKey, vo, ttlMillis());
        return vo;
    }

    private WrappedVO empty(LocalDate start, LocalDate end) {
        WrappedVO vo = new WrappedVO();
        vo.setFrom(start.toString());
        vo.setTo(end.toString());
        vo.setLowSample(true);
        vo.setTopDishes(new ArrayList<>());
        vo.setTopCanteens(new ArrayList<>());
        vo.setEstimatedCost(BigDecimal.ZERO);
        vo.setReviewAvg(BigDecimal.ZERO);
        vo.setPersonaName("干饭新星");
        return vo;
    }

    private LocalDate parseDate(String value, LocalDate fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return fallback;
        }
    }

    private int value(Integer value) {
        return value == null ? 0 : value;
    }

    private long proteinValue(BigDecimal protein) {
        if (protein == null) {
            return 0L;
        }
        return protein.setScale(0, RoundingMode.HALF_UP).longValue();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private <T> List<T> nullToEmpty(List<T> list) {
        return list == null ? Collections.emptyList() : list;
    }

    private long ttlMillis() {
        return Math.max(cacheSeconds, 1L) * 1000L;
    }
}
