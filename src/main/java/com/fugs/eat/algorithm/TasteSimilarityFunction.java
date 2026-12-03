package com.fugs.eat.algorithm;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * 口味邻居相似度：六维雷达余弦 0.7 + Top 标签 Jaccard 0.3。
 * 纯函数，缺数据时返回 0，不硬凑相似度。
 */
public final class TasteSimilarityFunction {

    private TasteSimilarityFunction() {
    }

    /** 余弦相似度：任一向量为空或长度不一致返回 0。 */
    public static double cosine(int[] a, int[] b) {
        if (a == null || b == null || a.length == 0 || a.length != b.length) {
            return 0.0;
        }
        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += (double) a[i] * b[i];
            normA += (double) a[i] * a[i];
            normB += (double) b[i] * b[i];
        }
        if (normA <= 0 || normB <= 0) {
            return 0.0;
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /** Jaccard 相似度：并集为空返回 0。 */
    public static double jaccard(Collection<String> a, Collection<String> b) {
        if (a == null || b == null || (a.isEmpty() && b.isEmpty())) {
            return 0.0;
        }
        Set<String> setA = new HashSet<>(a);
        Set<String> setB = new HashSet<>(b);
        if (setA.isEmpty() || setB.isEmpty()) {
            return 0.0;
        }
        setA.retainAll(setB);
        int intersection = setA.size();
        int union = new HashSet<>(a).size() + new HashSet<>(b).size() - intersection;
        if (union <= 0) {
            return 0.0;
        }
        return (double) intersection / union;
    }

    /** 综合相似度：0.7 * 余弦 + 0.3 * Jaccard。 */
    public static double combined(double cosine, double jaccard) {
        double value = 0.7 * clamp(cosine) + 0.3 * clamp(jaccard);
        return clamp(value);
    }

    /** 转成 0~100 的整数百分比。 */
    public static int percent(double combined) {
        return (int) Math.round(clamp(combined) * 100);
    }

    private static double clamp(double value) {
        if (value < 0) {
            return 0.0;
        }
        return Math.min(value, 1.0);
    }
}
