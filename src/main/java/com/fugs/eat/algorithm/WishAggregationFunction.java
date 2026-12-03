package com.fugs.eat.algorithm;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 许愿榜聚合：计数、同分按名称稳定排序、截断 Top N。
 * 纯函数，不依赖数据库。
 */
public final class WishAggregationFunction {

    private WishAggregationFunction() {
    }

    /** 按次数降序、名称升序取前 limit 项。 */
    public static <K> List<Map.Entry<K, Integer>> top(Map<K, Integer> counts, int limit) {
        List<Map.Entry<K, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort(Comparator
                .comparingInt((Map.Entry<K, Integer> e) -> e.getValue()).reversed()
                .thenComparing(e -> String.valueOf(e.getKey())));
        if (limit > 0 && entries.size() > limit) {
            return new ArrayList<>(entries.subList(0, limit));
        }
        return entries;
    }

    /** 标签计数；空值跳过。 */
    public static Map<String, Integer> countNames(Collection<String> names) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        if (names == null) {
            return counts;
        }
        for (String name : names) {
            if (name == null || name.trim().isEmpty()) {
                continue;
            }
            counts.merge(name.trim(), 1, Integer::sum);
        }
        return counts;
    }
}
