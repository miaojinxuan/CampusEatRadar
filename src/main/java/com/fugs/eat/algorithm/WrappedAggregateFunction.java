package com.fugs.eat.algorithm;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * 干饭 Wrapped 指标计算：日均、达标率、样本量判断。
 * 纯函数，不依赖数据库与 Spring。
 */
public final class WrappedAggregateFunction {

    /** 少于 3 餐视为样本较少，前端提示“再吃几次”。 */
    public static final int LOW_SAMPLE_MEALS = 3;

    private WrappedAggregateFunction() {
    }

    /** 区间天数，含首尾；非法区间返回 1，避免除零。 */
    public static int daysBetween(LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) {
            return 1;
        }
        return (int) (ChronoUnit.DAYS.between(from, to) + 1);
    }

    /** 日均值，四舍五入；天数非法按 1 处理。 */
    public static int dailyAverage(long total, int days) {
        if (days <= 0) {
            days = 1;
        }
        return (int) Math.round(total * 1.0 / days);
    }

    /** 达标率：实际 / 目标，限制在 0~200，便于前端画进度条。 */
    public static int percentOf(long actual, long target) {
        if (target <= 0) {
            return 0;
        }
        double value = actual * 100.0 / target;
        if (value < 0) {
            return 0;
        }
        return (int) Math.min(200, Math.round(value));
    }

    public static boolean lowSample(int mealCount) {
        return mealCount < LOW_SAMPLE_MEALS;
    }
}
