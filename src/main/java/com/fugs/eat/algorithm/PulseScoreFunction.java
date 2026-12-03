package com.fugs.eat.algorithm;

/**
 * 校园食潮打分：行为权重 × 指数时间衰减，再按本次最大值归一化到 0~100。
 *
 * <p>纯函数，不依赖数据库与 Spring，便于单测。时间差以小时计，
 * 半衰期固定 12 小时，越新的行为权重越高。</p>
 */
public final class PulseScoreFunction {

    /** 摇中。 */
    public static final int EVENT_PICK = 1;
    /** 确认吃过。 */
    public static final int EVENT_EATEN = 2;
    /** 记餐。 */
    public static final int EVENT_MEAL = 3;
    /** 有效评价。 */
    public static final int EVENT_REVIEW = 4;
    /** 收藏。 */
    public static final int EVENT_FAVORITE = 5;
    /** 不喜欢，保留低权重，避免完全忽略。 */
    public static final int EVENT_DISLIKE = 6;

    private static final double HALF_LIFE_HOURS = 12.0;

    private PulseScoreFunction() {
    }

    /**
     * 行为权重：吃过 &gt; 评价 &gt; 记餐 &gt; 摇中 &gt; 收藏 &gt; 不喜欢。
     * 未知类型返回 0，脏数据不影响整体排序。
     */
    public static double weightOf(int eventType) {
        switch (eventType) {
            case EVENT_EATEN:
                return 1.3;
            case EVENT_REVIEW:
                return 1.5;
            case EVENT_MEAL:
                return 1.2;
            case EVENT_PICK:
                return 1.0;
            case EVENT_FAVORITE:
                return 0.8;
            case EVENT_DISLIKE:
                return 0.5;
            default:
                return 0.0;
        }
    }

    /** 指数衰减：exp(-小时差 / 12)；时间差为负按 0 处理。 */
    public static double decay(double hours) {
        if (hours <= 0) {
            return 1.0;
        }
        return Math.exp(-hours / HALF_LIFE_HOURS);
    }

    /** 单类行为的热度贡献。 */
    public static double eventHeat(int eventType, int count, double avgHours) {
        if (count <= 0) {
            return 0.0;
        }
        return weightOf(eventType) * count * decay(avgHours);
    }

    /**
     * 归一化到 1~100：最高热度固定 100，其余按比例；
     * 最高热度为 0 时返回 0。至少为 1，保证前端热度条可见。
     */
    public static int toScore(double heat, double maxHeat) {
        if (heat <= 0 || maxHeat <= 0) {
            return 0;
        }
        int score = (int) Math.round(heat * 100.0 / maxHeat);
        if (score < 1) {
            return 1;
        }
        return Math.min(score, 100);
    }
}
