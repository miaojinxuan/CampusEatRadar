package com.fugs.eat.algorithm;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 批次 B 纯函数单测：三张卡打分与 Wrapped 指标计算。
 */
public class HighlightBatchBTest {

    @Test
    public void threeCardTypeNamesAreStable() {
        assertEquals("稳稳的幸福", ThreeCardScoringFunction.typeName(ThreeCardScoringFunction.TYPE_STEADY));
        assertEquals("今天尝鲜", ThreeCardScoringFunction.typeName(ThreeCardScoringFunction.TYPE_FRESH));
        assertEquals("轻负担", ThreeCardScoringFunction.typeName(ThreeCardScoringFunction.TYPE_LIGHT));
        assertEquals("稳稳的幸福", ThreeCardScoringFunction.typeName("unknown"));
    }

    @Test
    public void qualityUsesBayesAndConfidence() {
        assertEquals(1.0, ThreeCardScoringFunction.quality(new BigDecimal("5.0"), 10), 1e-9);
        assertEquals(0.28, ThreeCardScoringFunction.quality(null, 0), 1e-9);
        assertEquals(0.0, ThreeCardScoringFunction.quality(BigDecimal.ZERO, 5), 1e-9);
    }

    @Test
    public void budgetFitHandlesBudgetAndOverBudget() {
        assertEquals(0.8, ThreeCardScoringFunction.budgetFit(new BigDecimal("10"), new BigDecimal("20"), null), 1e-9);
        assertEquals(0.0, ThreeCardScoringFunction.budgetFit(new BigDecimal("30"), new BigDecimal("20"), null), 1e-9);
        assertEquals(1.0, ThreeCardScoringFunction.budgetFit(new BigDecimal("15"), null, new BigDecimal("15")), 1e-9);
    }

    @Test
    public void tasteMatchRewardsAlignedSpicyAndPrice() {
        double match = ThreeCardScoringFunction.tasteMatch(1, new BigDecimal("1"),
                new BigDecimal("12"), new BigDecimal("12"));
        assertEquals(1.0, match, 1e-9);
        double mismatch = ThreeCardScoringFunction.tasteMatch(4, new BigDecimal("0"),
                new BigDecimal("40"), new BigDecimal("12"));
        assertTrue(mismatch < 0.5);
    }

    @Test
    public void freshnessPenalizesRecentPicks() {
        assertEquals(1.0, ThreeCardScoringFunction.freshness(0, 0, false), 1e-9);
        assertEquals(0.48, ThreeCardScoringFunction.freshness(0, 0, true), 1e-9);
        assertTrue(ThreeCardScoringFunction.freshness(50, 10, false) < 0.5);
    }

    @Test
    public void healthRewardsLowCaloriesAndProtein() {
        double light = ThreeCardScoringFunction.health(300, new BigDecimal("30"));
        assertEquals(0.64, light, 1e-9);
        assertEquals(0.4, ThreeCardScoringFunction.health(null, null), 1e-9);
        assertTrue(light > ThreeCardScoringFunction.health(900, new BigDecimal("5")));
    }

    @Test
    public void cardScoresUseDifferentWeights() {
        double quality = 1.0;
        double freshness = 1.0;
        double other = 0.0;
        assertEquals(0.40, ThreeCardScoringFunction.score(
                ThreeCardScoringFunction.TYPE_STEADY, quality, other, other, other, other), 1e-9);
        assertEquals(0.15, ThreeCardScoringFunction.score(
                ThreeCardScoringFunction.TYPE_FRESH, quality, other, other, other, other), 1e-9);
        assertEquals(0.55, ThreeCardScoringFunction.score(
                ThreeCardScoringFunction.TYPE_FRESH, other, other, other, freshness, other), 1e-9);
        assertEquals(0.60, ThreeCardScoringFunction.score(
                ThreeCardScoringFunction.TYPE_LIGHT, other, other, other, other, quality), 1e-9);
    }

    @Test
    public void wrappedDaysAndAveragesAreSafe() {
        assertEquals(30, WrappedAggregateFunction.daysBetween(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 30)));
        assertEquals(1, WrappedAggregateFunction.daysBetween(
                LocalDate.of(2026, 12, 30), LocalDate.of(2026, 12, 1)));
        assertEquals(10, WrappedAggregateFunction.dailyAverage(300, 30));
        assertEquals(300, WrappedAggregateFunction.dailyAverage(300, 0));
    }

    @Test
    public void wrappedRatesCapAndSampleThreshold() {
        assertEquals(100, WrappedAggregateFunction.percentOf(2000, 2000));
        assertEquals(150, WrappedAggregateFunction.percentOf(3000, 2000));
        assertEquals(200, WrappedAggregateFunction.percentOf(9000, 2000));
        assertEquals(0, WrappedAggregateFunction.percentOf(100, 0));
        assertTrue(WrappedAggregateFunction.lowSample(2));
        assertFalse(WrappedAggregateFunction.lowSample(3));
    }
}
