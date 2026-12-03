package com.fugs.eat.algorithm;

import org.junit.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * 批次 C 纯函数单测：口味相似度、许愿榜聚合、评价可信度。
 */
public class HighlightBatchCTest {

    @Test
    public void cosineHandlesIdenticalOrthogonalAndBrokenInput() {
        assertEquals(1.0, TasteSimilarityFunction.cosine(
                new int[]{50, 60, 70}, new int[]{50, 60, 70}), 1e-9);
        assertEquals(0.0, TasteSimilarityFunction.cosine(
                new int[]{1, 0}, new int[]{0, 1}), 1e-9);
        assertEquals(0.0, TasteSimilarityFunction.cosine(
                new int[]{1, 2}, new int[]{1, 2, 3}), 1e-9);
        assertEquals(0.0, TasteSimilarityFunction.cosine(null, new int[]{1}), 1e-9);
        assertEquals(0.0, TasteSimilarityFunction.cosine(
                new int[]{0, 0}, new int[]{1, 2}), 1e-9);
    }

    @Test
    public void jaccardCountsIntersectionOverUnion() {
        assertEquals(1.0, TasteSimilarityFunction.jaccard(
                Arrays.asList("辣", "夜宵"), Arrays.asList("夜宵", "辣")), 1e-9);
        assertEquals(1.0 / 3.0, TasteSimilarityFunction.jaccard(
                Arrays.asList("辣", "夜宵"), Arrays.asList("辣", "早餐")), 1e-9);
        assertEquals(0.0, TasteSimilarityFunction.jaccard(
                Arrays.asList("辣"), Arrays.asList("甜")), 1e-9);
        assertEquals(0.0, TasteSimilarityFunction.jaccard(null, null), 1e-9);
    }

    @Test
    public void combinedWeightsCosineAndTags() {
        assertEquals(0.7, TasteSimilarityFunction.combined(1.0, 0.0), 1e-9);
        assertEquals(0.3, TasteSimilarityFunction.combined(0.0, 1.0), 1e-9);
        assertEquals(0.65, TasteSimilarityFunction.combined(0.5, 1.0), 1e-9);
        assertEquals(0.0, TasteSimilarityFunction.combined(-1.0, -1.0), 1e-9);
        assertEquals(65, TasteSimilarityFunction.percent(0.65));
    }

    @Test
    public void wishTopSortsByCountThenNameAndLimits() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("夜宵", 2);
        counts.put("减脂", 5);
        counts.put("早餐", 2);
        List<Map.Entry<String, Integer>> top = WishAggregationFunction.top(counts, 2);
        assertEquals(2, top.size());
        assertEquals("减脂", top.get(0).getKey());
        assertEquals("夜宵", top.get(1).getKey());
    }

    @Test
    public void wishCountNamesSkipsBlank() {
        Map<String, Integer> counts = WishAggregationFunction.countNames(
                Arrays.asList("辣", "辣", " ", null, "夜宵"));
        assertEquals(Integer.valueOf(2), counts.get("辣"));
        assertEquals(Integer.valueOf(1), counts.get("夜宵"));
        assertEquals(2, counts.size());
    }

    @Test
    public void reviewTrustScorePenalizesRiskAndReports() {
        assertEquals(100, ReviewTrustFunction.score(0, 0, 0, 100));
        assertEquals(80, ReviewTrustFunction.score(40, 0, 0, 100));
        assertEquals(74, ReviewTrustFunction.score(40, 1, 3, 120));
        assertEquals(0, ReviewTrustFunction.score(300, 3, 0, 0));
        assertEquals(100, ReviewTrustFunction.score(null, 0, 3, 100));
    }

    @Test
    public void reviewTrustLevelUsesThresholdsAndNewUserWindow() {
        assertEquals(ReviewTrustFunction.LEVEL_TRUSTED,
                ReviewTrustFunction.level(80, 30, 7, 80, 60));
        assertEquals(ReviewTrustFunction.LEVEL_NORMAL,
                ReviewTrustFunction.level(60, 30, 7, 80, 60));
        assertEquals(ReviewTrustFunction.LEVEL_DISPUTED,
                ReviewTrustFunction.level(59, 30, 7, 80, 60));
        assertEquals(ReviewTrustFunction.LEVEL_NEW,
                ReviewTrustFunction.level(100, 3, 7, 80, 60));
        assertEquals("可信", ReviewTrustFunction.label(ReviewTrustFunction.LEVEL_TRUSTED));
        assertEquals("争议", ReviewTrustFunction.label(ReviewTrustFunction.LEVEL_DISPUTED));
        assertEquals("新用户", ReviewTrustFunction.label(ReviewTrustFunction.LEVEL_NEW));
        assertEquals("正常", ReviewTrustFunction.label("unknown"));
    }
}
