package com.fugs.eat.algorithm;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 指数时间衰减：w = 0.5 ^ (age / halfLife)。
 *
 * 今天的评价权重 1，一个半衰期前 0.5，两个半衰期前 0.25。
 */
public final class TimeDecay {

    private TimeDecay() {
    }

    /**
     * @param createTime   评价时间
     * @param now          当前时间
     * @param halfLifeDays 半衰期（天）
     */
    public static double weight(LocalDateTime createTime, LocalDateTime now, double halfLifeDays) {
        if (createTime == null || now == null || halfLifeDays <= 0) {
            return 0;
        }
        double days = ChronoUnit.MINUTES.between(createTime, now) / 1440.0;
        if (days < 0) {
            days = 0;
        }
        return Math.pow(0.5, days / halfLifeDays);
    }
}
