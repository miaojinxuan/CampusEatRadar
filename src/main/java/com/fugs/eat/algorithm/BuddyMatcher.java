package com.fugs.eat.algorithm;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 饭搭子匹配分：纯函数，无 Spring 依赖。
 * <p>
 * score = 共同标签数×3 + 同活动类型×2 + 同菜品×2 + 7 天新鲜度(0~3) + 发起人信用分/100。
 * 新鲜度按“距离活动开始”线性衰减，越近越高；已开始或超过 7 天记 0。
 */
public final class BuddyMatcher {

    private static final double DAY_HOURS = 24.0;
    private static final double FRESH_WINDOW_DAYS = 7.0;
    private static final double MAX_FRESH = 3.0;

    private BuddyMatcher() {
    }

    public static double score(int commonTagCount, boolean sameActivityType, boolean sameDish,
                               LocalDateTime startTime, LocalDateTime now, int credit) {
        double total = Math.max(commonTagCount, 0) * 3.0;
        if (sameActivityType) {
            total += 2.0;
        }
        if (sameDish) {
            total += 2.0;
        }
        total += freshness(startTime, now);
        total += Math.max(credit, 0) / 100.0;
        return Math.round(total * 100.0) / 100.0;
    }

    /** 7 天内线性衰减：现在开始=3，7 天后=0。 */
    public static double freshness(LocalDateTime startTime, LocalDateTime now) {
        if (startTime == null || now == null) {
            return 0;
        }
        double hours = Duration.between(now, startTime).toMinutes() / 60.0;
        if (hours < 0) {
            return 0;
        }
        double days = hours / DAY_HOURS;
        if (days >= FRESH_WINDOW_DAYS) {
            return 0;
        }
        return Math.round(MAX_FRESH * (1 - days / FRESH_WINDOW_DAYS) * 100.0) / 100.0;
    }
}
