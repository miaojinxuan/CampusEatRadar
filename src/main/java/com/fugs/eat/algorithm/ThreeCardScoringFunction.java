package com.fugs.eat.algorithm;

import java.math.BigDecimal;

/**
 * 三张卡打分：把候选菜品的口碑、口味、预算、新鲜度、健康匹配归一后加权。
 *
 * <p>三张卡使用不同权重：稳稳的幸福更看口碑与预算，今天尝鲜更看新鲜度，
 * 轻负担更看热量与蛋白质。纯函数，便于单测与调参。</p>
 */
public final class ThreeCardScoringFunction {

    public static final String TYPE_STEADY = "steady";
    public static final String TYPE_FRESH = "fresh";
    public static final String TYPE_LIGHT = "light";

    private ThreeCardScoringFunction() {
    }

    public static String typeName(String type) {
        if (TYPE_FRESH.equals(type)) {
            return "今天尝鲜";
        }
        if (TYPE_LIGHT.equals(type)) {
            return "轻负担";
        }
        return "稳稳的幸福";
    }

    /** 口碑质量：贝叶斯分归一到 0~1，评价数越少置信度越低。 */
    public static double quality(BigDecimal bayesScore, Integer scoreCnt) {
        double score = bayesScore == null ? 3.5 : bayesScore.doubleValue();
        double base = clamp(score / 5.0, 0.0, 1.0);
        int cnt = scoreCnt == null ? 0 : scoreCnt;
        double confidence = clamp(0.4 + cnt / 10.0, 0.4, 1.0);
        return base * confidence;
    }

    /**
     * 预算匹配：有预算时越接近上限且不超支越好；无预算时参考用户历史均价。
     * 无历史均价则按 25 元以内更优做温和衰减。
     */
    public static double budgetFit(BigDecimal price, BigDecimal budget, BigDecimal priceAvg) {
        if (price == null) {
            return 0.5;
        }
        double value = price.doubleValue();
        if (budget != null && budget.doubleValue() > 0) {
            double b = budget.doubleValue();
            if (value > b) {
                return 0.0;
            }
            return clamp(1.0 - value / b * 0.4, 0.3, 1.0);
        }
        if (priceAvg != null && priceAvg.doubleValue() > 0) {
            double avg = priceAvg.doubleValue();
            double diff = Math.abs(value - avg) / avg;
            return clamp(1.0 - diff, 0.0, 1.0);
        }
        return clamp(1.0 - value / 50.0, 0.2, 1.0);
    }

    /**
     * 口味匹配：辣度与用户习惯接近加分，价格接近历史均价加分。
     * 用户没有辣度画像时给 0.7 的中性分，避免冷启动全为 0。
     */
    public static double tasteMatch(Integer spicyLevel, BigDecimal spicyAvg,
                                    BigDecimal price, BigDecimal priceAvg) {
        double spicy = 0.7;
        if (spicyAvg != null) {
            double level = spicyLevel == null ? 0 : spicyLevel;
            double diff = Math.abs(level - spicyAvg.doubleValue());
            spicy = clamp(1.0 - diff / 4.0, 0.0, 1.0);
        }
        double priceFit = budgetFit(price, null, priceAvg);
        return clamp(spicy * 0.6 + priceFit * 0.4, 0.0, 1.0);
    }

    /** 新鲜度：被摇次数越少越新鲜；评价少于 3 条视为新菜加成；24 小时内摇过则明显降权。 */
    public static double freshness(Integer pickCnt, Integer scoreCnt, boolean recent) {
        int picks = pickCnt == null ? 0 : pickCnt;
        double fresh = 1.0 / (1.0 + Math.log(1.0 + picks));
        int cnt = scoreCnt == null ? 0 : scoreCnt;
        if (cnt < 3) {
            fresh += 0.2;
        }
        if (recent) {
            fresh *= 0.4;
        }
        return clamp(fresh, 0.0, 1.0);
    }

    /** 健康匹配：热量越低越好，蛋白质越高越好；无营养数据给 0.4 的中性偏弱分。 */
    public static double health(Integer kcal, BigDecimal protein) {
        if (kcal == null || kcal <= 0) {
            return 0.4;
        }
        double energy = clamp(1.0 - kcal / 1000.0, 0.0, 1.0);
        double proteinScore = protein == null ? 0.0 : clamp(protein.doubleValue() / 60.0, 0.0, 1.0);
        return clamp(energy * 0.7 + proteinScore * 0.3, 0.0, 1.0);
    }

    /** 按卡类型加权求和，权重之和为 1。 */
    public static double score(String type, double quality, double taste,
                               double budget, double freshness, double health) {
        if (TYPE_FRESH.equals(type)) {
            return 0.15 * quality + 0.15 * taste + 0.10 * budget
                    + 0.55 * freshness + 0.05 * health;
        }
        if (TYPE_LIGHT.equals(type)) {
            return 0.10 * quality + 0.10 * taste + 0.10 * budget
                    + 0.10 * freshness + 0.60 * health;
        }
        return 0.40 * quality + 0.25 * taste + 0.20 * budget
                + 0.05 * freshness + 0.10 * health;
    }

    private static double clamp(double value, double min, double max) {
        if (value < min) {
            return min;
        }
        return Math.min(value, max);
    }
}
