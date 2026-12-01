package com.fugs.eat.algorithm;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.ToDoubleFunction;

/**
 * 加权轮盘：前缀和 + 二分，单次 O(log n)。
 *
 * 把权重看成长度不等的格子拼成尺子，在 [0, total) 均匀取点，
 * 落在哪个格子就选哪个，命中概率严格正比于权重。
 */
public final class WeightedRandom {

    /** 权重下限，避免无评价的菜永远摇不到。 */
    public static final double MIN_WEIGHT = 0.05;

    private WeightedRandom() {
    }

    public static <T> T pick(List<T> items, ToDoubleFunction<T> weightFn) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        int size = items.size();
        double total = 0;
        double[] prefix = new double[size];
        for (int i = 0; i < size; i++) {
            total += Math.max(weightFn.applyAsDouble(items.get(i)), MIN_WEIGHT);
            prefix[i] = total;
        }
        double r = ThreadLocalRandom.current().nextDouble() * total;
        int idx = Arrays.binarySearch(prefix, r);
        if (idx < 0) {
            idx = -idx - 1;
        }
        return items.get(Math.min(idx, size - 1));
    }
}
