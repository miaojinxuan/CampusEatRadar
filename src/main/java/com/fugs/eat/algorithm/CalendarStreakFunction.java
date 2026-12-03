package com.fugs.eat.algorithm;

import java.time.LocalDate;
import java.util.Set;

/**
 * 干饭日历：连续天数与单日热度分级。
 *
 * <p>连续天数从今天（今天没有记录则从昨天）向前回溯，遇到断档即停；
 * 最长连续对给定日期集合排序后线性扫描。均为纯函数。</p>
 */
public final class CalendarStreakFunction {

    private CalendarStreakFunction() {
    }

    /** 当前连续天数：今天未记录时允许从昨天开始，符合“还没吃但还没断”的直觉。 */
    public static int currentStreak(Set<LocalDate> activeDates, LocalDate today) {
        if (activeDates == null || activeDates.isEmpty() || today == null) {
            return 0;
        }
        LocalDate cursor = activeDates.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (activeDates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    /** 最长连续天数：按日期升序扫描，后一天等于前一天加一天则累加。 */
    public static int longestStreak(Set<LocalDate> activeDates) {
        if (activeDates == null || activeDates.isEmpty()) {
            return 0;
        }
        LocalDate[] dates = activeDates.toArray(new LocalDate[0]);
        java.util.Arrays.sort(dates);
        int longest = 1;
        int current = 1;
        for (int i = 1; i < dates.length; i++) {
            if (dates[i].equals(dates[i - 1].plusDays(1))) {
                current++;
            } else {
                current = 1;
            }
            if (current > longest) {
                longest = current;
            }
        }
        return longest;
    }

    /**
     * 单日热度 0~3：
     * 0 无行为；1 有记餐（或其他单一行为）；2 记餐 + 评价；3 记餐 + 评价 + 摇中吃过。
     */
    public static int heatLevel(int mealCnt, int reviewCnt, int pickCnt) {
        boolean hasMeal = mealCnt > 0;
        boolean hasReview = reviewCnt > 0;
        boolean hasPick = pickCnt > 0;
        if (hasMeal && hasReview && hasPick) {
            return 3;
        }
        if (hasMeal && hasReview) {
            return 2;
        }
        if (hasMeal || hasReview || hasPick) {
            return 1;
        }
        return 0;
    }
}
