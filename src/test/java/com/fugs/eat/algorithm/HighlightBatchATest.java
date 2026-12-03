package com.fugs.eat.algorithm;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 批次 A 三个亮点功能的纯函数单测：食潮打分、组合键、日历连续天数。
 */
public class HighlightBatchATest {

    @Test
    public void pulseWeightFollowsDesign() {
        assertEquals(1.0, PulseScoreFunction.weightOf(PulseScoreFunction.EVENT_PICK), 1e-9);
        assertEquals(1.3, PulseScoreFunction.weightOf(PulseScoreFunction.EVENT_EATEN), 1e-9);
        assertEquals(1.2, PulseScoreFunction.weightOf(PulseScoreFunction.EVENT_MEAL), 1e-9);
        assertEquals(1.5, PulseScoreFunction.weightOf(PulseScoreFunction.EVENT_REVIEW), 1e-9);
        assertEquals(0.8, PulseScoreFunction.weightOf(PulseScoreFunction.EVENT_FAVORITE), 1e-9);
        assertEquals(0.5, PulseScoreFunction.weightOf(PulseScoreFunction.EVENT_DISLIKE), 1e-9);
        assertEquals(0.0, PulseScoreFunction.weightOf(99), 1e-9);
    }

    @Test
    public void pulseDecayHalvesEveryTwelveHours() {
        assertEquals(1.0, PulseScoreFunction.decay(0), 1e-9);
        assertEquals(1.0, PulseScoreFunction.decay(-3), 1e-9);
        assertEquals(Math.exp(-1), PulseScoreFunction.decay(12), 1e-9);
        assertEquals(Math.exp(-2), PulseScoreFunction.decay(24), 1e-9);
    }

    @Test
    public void pulseEventHeatCombinesWeightCountAndDecay() {
        assertEquals(3.0, PulseScoreFunction.eventHeat(PulseScoreFunction.EVENT_PICK, 3, 0), 1e-9);
        assertEquals(0.0, PulseScoreFunction.eventHeat(PulseScoreFunction.EVENT_PICK, 0, 0), 1e-9);
    }

    @Test
    public void pulseScoreNormalizesToOneHundredAndKeepsVisible() {
        assertEquals(100, PulseScoreFunction.toScore(10, 10));
        assertEquals(50, PulseScoreFunction.toScore(5, 10));
        assertEquals(1, PulseScoreFunction.toScore(0.001, 10));
        assertEquals(0, PulseScoreFunction.toScore(0, 10));
        assertEquals(0, PulseScoreFunction.toScore(5, 0));
    }

    @Test
    public void comboKeyDedupesAndSortsRegardlessOfOrder() {
        List<Long> a = ComboKeyFunction.normalize(26L, "3,40");
        List<Long> b = ComboKeyFunction.normalize(3L, "26,40");
        assertEquals(Arrays.asList(3L, 26L, 40L), a);
        assertEquals(a, b);
        assertEquals("3-26-40", ComboKeyFunction.key(a));
    }

    @Test
    public void comboKeySkipsDirtyIds() {
        List<Long> ids = ComboKeyFunction.normalize(5L, "5,abc, ,-2,8");
        assertEquals(Arrays.asList(5L, 8L), ids);
        assertTrue(ComboKeyFunction.key(ids).equals("5-8"));
    }

    @Test
    public void currentStreakAllowsStartingFromYesterday() {
        Set<LocalDate> dates = new HashSet<>(Arrays.asList(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 2),
                LocalDate.of(2026, 12, 3)));
        LocalDate today = LocalDate.of(2026, 12, 4);
        assertEquals(3, CalendarStreakFunction.currentStreak(dates, today));
        dates.add(today);
        assertEquals(4, CalendarStreakFunction.currentStreak(dates, today));
    }

    @Test
    public void longestStreakScansAcrossGaps() {
        Set<LocalDate> dates = new HashSet<>(Arrays.asList(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 2),
                LocalDate.of(2026, 12, 5),
                LocalDate.of(2026, 12, 6),
                LocalDate.of(2026, 12, 7)));
        assertEquals(3, CalendarStreakFunction.longestStreak(dates));
        assertEquals(0, CalendarStreakFunction.longestStreak(new HashSet<>()));
    }

    @Test
    public void heatLevelMatchesSpecification() {
        assertEquals(0, CalendarStreakFunction.heatLevel(0, 0, 0));
        assertEquals(1, CalendarStreakFunction.heatLevel(2, 0, 0));
        assertEquals(1, CalendarStreakFunction.heatLevel(0, 1, 0));
        assertEquals(2, CalendarStreakFunction.heatLevel(1, 1, 0));
        assertEquals(3, CalendarStreakFunction.heatLevel(1, 1, 1));
    }
}
