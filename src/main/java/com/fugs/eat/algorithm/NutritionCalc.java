package com.fugs.eat.algorithm;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 饮食营养计算：纯函数、无 Spring 依赖，可直接单测。
 *
 * <p>口径：
 * <ul>
 *   <li>BMR 用 Mifflin-St Jeor；TDEE = BMR × 活动系数；</li>
 *   <li>减脂在 TDEE 上减 400 且不低于 BMR，增肌加 300，维持不变；</li>
 *   <li>蛋白 1.2~1.6 g/kg，脂肪占总热量 25%~30%，碳水 = 剩余热量 ÷ 4；</li>
 *   <li>份数只允许 0.25 的整数倍，营养 = 单份 × 份数，保留 1 位小数。</li>
 * </ul>
 * 结果仅供课程演示，不构成医学或营养学建议。</p>
 */
public final class NutritionCalc {

    /** 活动系数：1 久坐 / 2 轻度 / 3 中度 / 4 高强度 / 5 极高。 */
    private static final double[] ACTIVITY_FACTORS = {1.2, 1.375, 1.55, 1.725, 1.9};

    /** 最小份数与最大份数。 */
    public static final double MIN_SERVINGS = 0.25;
    public static final double MAX_SERVINGS = 5.0;

    private NutritionCalc() {
    }

    /** 基础代谢（千卡/天）：男 +5，女 −161。 */
    public static int bmr(int gender, double weightKg, double heightCm, int age) {
        double base = 10 * weightKg + 6.25 * heightCm - 5 * age;
        return (int) Math.round(gender == 2 ? base - 161 : base + 5);
    }

    /** 每日总消耗：活动系数越界按轻度处理。 */
    public static int tdee(int bmr, int activityLevel) {
        int index = activityLevel < 1 || activityLevel > 5 ? 1 : activityLevel - 1;
        return (int) Math.round(bmr * ACTIVITY_FACTORS[index]);
    }

    /**
     * 目标热量：减脂 max(BMR, TDEE−400)、维持 TDEE、增肌 TDEE+300，
     * 结果取整到 10 千卡，便于展示。
     */
    public static int targetCalories(int bmr, int tdee, int goal) {
        int target;
        if (goal == 1) {
            target = Math.max(bmr, tdee - 400);
        } else if (goal == 3) {
            target = tdee + 300;
        } else {
            target = tdee;
        }
        return Math.round(target / 10f) * 10;
    }

    /** 蛋白目标：减脂/增肌 1.6 g/kg，维持 1.2 g/kg。 */
    public static BigDecimal proteinGrams(double weightKg, int goal) {
        double ratio = goal == 2 ? 1.2 : 1.6;
        return round1(weightKg * ratio);
    }

    /** 脂肪目标：减脂 25%、维持 27%、增肌 30% 总热量，1 g 脂肪 = 9 千卡。 */
    public static BigDecimal fatGrams(int targetCalories, int goal) {
        double ratio = goal == 1 ? 0.25 : (goal == 3 ? 0.30 : 0.27);
        return round1(targetCalories * ratio / 9.0);
    }

    /** 碳水目标：剩余热量 ÷ 4，不足 0 时按 0 处理。 */
    public static BigDecimal carbsGrams(int targetCalories, BigDecimal protein, BigDecimal fat) {
        double remaining = targetCalories - protein.doubleValue() * 4 - fat.doubleValue() * 9;
        return round1(Math.max(remaining, 0) / 4.0);
    }

    /** 份数是否合法：0.25 的整数倍且在区间内。 */
    public static boolean validServings(double servings) {
        if (servings < MIN_SERVINGS || servings > MAX_SERVINGS) {
            return false;
        }
        double quarters = servings * 4;
        return Math.abs(quarters - Math.round(quarters)) < 1e-6;
    }

    /** 按份数缩放营养值（蛋白/脂肪/碳水/纤维），保留 1 位小数。 */
    public static BigDecimal scale(BigDecimal base, double servings) {
        if (base == null) {
            return null;
        }
        return base.multiply(BigDecimal.valueOf(servings)).setScale(1, RoundingMode.HALF_UP);
    }

    /** 按份数缩放热量，四舍五入到整数千卡。 */
    public static int scaleCalories(int base, double servings) {
        return (int) Math.round(base * servings);
    }

    /** ±10% 展示区间下限。 */
    public static int rangeMin(int value) {
        return (int) Math.floor(value * 0.9);
    }

    /** ±10% 展示区间上限。 */
    public static int rangeMax(int value) {
        return (int) Math.ceil(value * 1.1);
    }

    private static BigDecimal round1(double value) {
        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP);
    }
}
