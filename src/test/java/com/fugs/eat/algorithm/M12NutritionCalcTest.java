package com.fugs.eat.algorithm;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * M12 营养计算口径：BMR/TDEE、目标热量、宏量、份数换算与区间。
 */
public class M12NutritionCalcTest {

    @Test
    public void bmrFollowsMifflinStJeor() {
        // 男 70kg / 175cm / 25 岁：10*70 + 6.25*175 - 5*25 + 5 = 1673.75 → 1674
        assertEquals(1674, NutritionCalc.bmr(1, 70, 175, 25));
        // 女 60kg / 165cm / 24 岁：10*60 + 6.25*165 - 5*24 - 161 = 1350.25 → 1350
        assertEquals(1350, NutritionCalc.bmr(2, 60, 165, 24));
    }

    @Test
    public void tdeeUsesActivityFactor() {
        assertEquals(2009, NutritionCalc.tdee(1674, 1));
        assertEquals(2302, NutritionCalc.tdee(1674, 2));
        assertEquals(3181, NutritionCalc.tdee(1674, 5));
        // 越界活动量按轻度处理
        assertEquals(2302, NutritionCalc.tdee(1674, 9));
    }

    @Test
    public void targetCaloriesKeepsCutAboveBmr() {
        assertEquals(1900, NutritionCalc.targetCalories(1674, 2302, 1));
        assertEquals(2300, NutritionCalc.targetCalories(1674, 2302, 2));
        assertEquals(2600, NutritionCalc.targetCalories(1674, 2302, 3));
        // TDEE-400 低于 BMR 时取 BMR
        assertEquals(1700, NutritionCalc.targetCalories(1700, 2000, 1));
    }

    @Test
    public void macrosFollowGoal() {
        assertEquals(new BigDecimal("112.0"), NutritionCalc.proteinGrams(70, 1));
        assertEquals(new BigDecimal("84.0"), NutritionCalc.proteinGrams(70, 2));
        assertEquals(new BigDecimal("52.8"), NutritionCalc.fatGrams(1900, 1));
        assertEquals(new BigDecimal("57.0"), NutritionCalc.fatGrams(1900, 2));
        assertEquals(new BigDecimal("63.3"), NutritionCalc.fatGrams(1900, 3));
        // 1900 - 112*4 - 52.8*9 = 976.8 → /4 = 244.2
        assertEquals(new BigDecimal("244.2"),
                NutritionCalc.carbsGrams(1900, new BigDecimal("112.0"), new BigDecimal("52.8")));
    }

    @Test
    public void servingsValidationAllowsQuarterSteps() {
        assertTrue(NutritionCalc.validServings(0.25));
        assertTrue(NutritionCalc.validServings(0.5));
        assertTrue(NutritionCalc.validServings(1.25));
        assertTrue(NutritionCalc.validServings(5));
        assertFalse(NutritionCalc.validServings(0));
        assertFalse(NutritionCalc.validServings(0.3));
        assertFalse(NutritionCalc.validServings(1.1));
        assertFalse(NutritionCalc.validServings(5.25));
    }

    @Test
    public void scaleSnapshotsByServings() {
        assertEquals(360, NutritionCalc.scaleCalories(720, 0.5));
        assertEquals(new BigDecimal("16.0"), NutritionCalc.scale(new BigDecimal("32.0"), 0.5));
        assertEquals(new BigDecimal("33.0"), NutritionCalc.scale(new BigDecimal("22.0"), 1.5));
    }

    @Test
    public void rangeIsTenPercent() {
        assertEquals(1710, NutritionCalc.rangeMin(1900));
        assertEquals(2090, NutritionCalc.rangeMax(1900));
    }
}
