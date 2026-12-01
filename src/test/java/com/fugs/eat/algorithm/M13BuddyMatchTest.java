package com.fugs.eat.algorithm;

import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * M13 标签规范化与搭子匹配分单测。
 */
public class M13BuddyMatchTest {

    @Test
    public void normalizeTrimsAndLowercases() {
        assertEquals("火锅", TagNormalizer.normalize("  #火锅 "));
        assertEquals("springboot", TagNormalizer.normalize(" Spring Boot "));
        assertEquals("川菜", TagNormalizer.normalize("川-菜"));
        assertEquals("羽毛球", TagNormalizer.normalize("羽毛球\u3000"));
    }

    @Test
    public void normalizeRejectsBlankAndSymbols() {
        assertNull(TagNormalizer.normalize(null));
        assertNull(TagNormalizer.normalize("   "));
        assertNull(TagNormalizer.normalize("# - _ ,"));
    }

    @Test
    public void normalizeConvertsFullWidth() {
        assertEquals("abc123", TagNormalizer.normalize("ＡＢＣ１２３"));
    }

    @Test
    public void scoreCombinesAllFactors() {
        LocalDateTime now = LocalDateTime.of(2026, 11, 28, 10, 0);
        LocalDateTime start = now.plusDays(1);
        double score = BuddyMatcher.score(2, true, true, start, now, 100);
        // 2×3 + 2(同活动) + 2(同菜品) + 2.57 + 1 = 13.57
        assertEquals(13.57, score, 0.001);
    }

    @Test
    public void sameDishAddsTwoPoints() {
        LocalDateTime now = LocalDateTime.of(2026, 11, 28, 10, 0);
        double without = BuddyMatcher.score(0, false, false, now.plusDays(1), now, 0);
        double with = BuddyMatcher.score(0, false, true, now.plusDays(1), now, 0);
        assertEquals(2.0, with - without, 0.001);
    }

    @Test
    public void scoreDropsWhenNoCommonTag() {
        LocalDateTime now = LocalDateTime.of(2026, 11, 28, 10, 0);
        double score = BuddyMatcher.score(0, false, false, now.plusDays(1), now, 0);
        assertEquals(2.57, score, 0.001);
    }

    @Test
    public void freshnessDecaysToZeroAfterSevenDays() {
        LocalDateTime now = LocalDateTime.of(2026, 11, 28, 10, 0);
        assertEquals(3.0, BuddyMatcher.freshness(now, now), 0.001);
        assertEquals(0.0, BuddyMatcher.freshness(now.plusDays(7), now), 0.001);
        assertEquals(0.0, BuddyMatcher.freshness(now.minusDays(1), now), 0.001);
        assertTrue(BuddyMatcher.freshness(now.plusDays(3), now) < 3.0);
    }

    @Test
    public void negativeInputsAreClamped() {
        LocalDateTime now = LocalDateTime.of(2026, 11, 28, 10, 0);
        double score = BuddyMatcher.score(-2, false, false, now.plusDays(7), now, -50);
        assertEquals(0.0, score, 0.001);
    }

    @Test
    public void splitTagsSupportsChineseSeparators() {
        assertEquals(java.util.Arrays.asList("下饭", "量大", "麻辣"),
                TagNormalizer.split("下饭,量大、麻辣"));
        assertEquals(java.util.Arrays.asList("清淡", "早餐"),
                TagNormalizer.split(" 清淡 ，早餐 "));
        assertTrue(TagNormalizer.split(null).isEmpty());
        assertTrue(TagNormalizer.split(" ,、 ").isEmpty());
    }
}
