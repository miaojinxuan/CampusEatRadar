package com.fugs.eat.service.highlight;

import com.fugs.eat.algorithm.CalendarStreakFunction;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.mapper.HighlightMapper;
import com.fugs.eat.vo.ActivityDayRowVO;
import com.fugs.eat.vo.CalendarDayVO;
import com.fugs.eat.vo.MealCalendarVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 干饭日历：按月聚合本人记餐、摇中吃过与评价，输出逐日热度与连续天数。
 *
 * <p>连续天数需要跨月追溯，因此查询窗口从月初前 60 天开始；
 * 只读本人数据，结果缓存默认 120 秒。</p>
 */
@Service
public class MealCalendarService {

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final int STREAK_LOOKBACK_DAYS = 60;

    private static final LocalCache<String, MealCalendarVO> CACHE = new LocalCache<>();

    @Autowired
    private HighlightMapper highlightMapper;

    @Value("${highlight.meal-calendar.enabled:true}")
    private boolean enabled;

    @Value("${highlight.meal-calendar.cache-seconds:120}")
    private long cacheSeconds;

    /**
     * @param month yyyy-MM，为空或非法时回落到当前月
     */
    public MealCalendarVO calendar(Long userId, String month) {
        if (!enabled || userId == null) {
            return empty(YearMonth.now());
        }
        YearMonth target = parseMonth(month);
        String cacheKey = "hl:cal:" + userId + ":" + target;
        MealCalendarVO cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        LocalDate monthStart = target.atDay(1);
        LocalDate monthEnd = target.atEndOfMonth();
        LocalDate queryStart = monthStart.minusDays(STREAK_LOOKBACK_DAYS);
        LocalDate today = LocalDate.now();
        // 连续天数按“今天”回溯：查看历史月份时也要取到今天的数据
        LocalDate queryEnd = monthEnd.isAfter(today) ? monthEnd : today;

        Map<LocalDate, int[]> byDate = new HashMap<>();
        for (ActivityDayRowVO row : highlightMapper.selectActivityDays(
                userId, queryStart.toString(), queryEnd.toString())) {
            LocalDate date = parseDate(row.getDate());
            if (date == null) {
                continue;
            }
            int count = row.getCnt() == null ? 0 : row.getCnt();
            int[] counter = byDate.computeIfAbsent(date, k -> new int[3]);
            if ("meal".equals(row.getSource())) {
                counter[0] += count;
            } else if ("pick".equals(row.getSource())) {
                counter[2] += count;
            } else if ("review".equals(row.getSource())) {
                counter[1] += count;
            }
        }

        MealCalendarVO vo = new MealCalendarVO();
        vo.setMonth(target.format(MONTH_FORMAT));

        List<CalendarDayVO> days = new ArrayList<>(monthEnd.getDayOfMonth());
        int activeDays = 0;
        int mealCount = 0;
        for (int day = 1; day <= monthEnd.getDayOfMonth(); day++) {
            LocalDate date = target.atDay(day);
            int[] counter = byDate.get(date);
            int meal = counter == null ? 0 : counter[0];
            int review = counter == null ? 0 : counter[1];
            int pick = counter == null ? 0 : counter[2];

            CalendarDayVO item = new CalendarDayVO();
            item.setDate(date.toString());
            item.setDayOfMonth(day);
            item.setMealCnt(meal);
            item.setReviewCnt(review);
            item.setPickCnt(pick);
            item.setHeat(CalendarStreakFunction.heatLevel(meal, review, pick));
            days.add(item);

            if (item.getHeat() > 0) {
                activeDays++;
            }
            mealCount += meal;
        }
        vo.setDays(days);
        vo.setActiveDays(activeDays);
        vo.setMealCount(mealCount);

        Set<LocalDate> activeDates = new HashSet<>(byDate.keySet());
        vo.setCurrentStreak(CalendarStreakFunction.currentStreak(activeDates, today));
        vo.setLongestStreak(CalendarStreakFunction.longestStreak(activeDates));

        CACHE.put(cacheKey, vo, ttlMillis());
        return vo;
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.trim().isEmpty()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(month.trim(), MONTH_FORMAT);
        } catch (DateTimeParseException e) {
            return YearMonth.now();
        }
    }

    private LocalDate parseDate(String date) {
        if (date == null || date.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private MealCalendarVO empty(YearMonth month) {
        MealCalendarVO vo = new MealCalendarVO();
        vo.setMonth(month.format(MONTH_FORMAT));
        vo.setDays(new ArrayList<>());
        return vo;
    }

    private long ttlMillis() {
        return Math.max(cacheSeconds, 1L) * 1000L;
    }
}
