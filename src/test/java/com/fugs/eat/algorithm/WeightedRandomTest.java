package com.fugs.eat.algorithm;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * 10 万次抽样，实际命中率与理论概率误差 < 1%。
 */
public class WeightedRandomTest {

    @Test
    public void distributionMatchesWeights() {
        List<String> items = Arrays.asList("A", "B", "C");
        double[] weights = {0.6, 0.3, 0.1};
        int rounds = 100000;
        int[] hits = new int[items.size()];

        for (int i = 0; i < rounds; i++) {
            String picked = WeightedRandom.pick(items, s -> weights[items.indexOf(s)]);
            hits[items.indexOf(picked)]++;
        }

        for (int i = 0; i < weights.length; i++) {
            double actual = hits[i] / (double) rounds;
            assertEquals("菜品 " + items.get(i) + " 命中率偏差过大",
                    weights[i], actual, 0.01);
        }
    }

    @Test
    public void zeroWeightStillHasChance() {
        List<String> items = Arrays.asList("热门", "冷门");
        int rounds = 20000;
        int cold = 0;
        for (int i = 0; i < rounds; i++) {
            String picked = WeightedRandom.pick(items, s -> "热门".equals(s) ? 10 : 0);
            if ("冷门".equals(picked)) {
                cold++;
            }
        }
        assertTrue("权重为 0 的菜也应被下限托底摇到", cold > 0);
        assertTrue("冷门概率不应超过下限期", cold / (double) rounds < 0.02);
    }

    @Test
    public void emptyListReturnsNull() {
        assertNotNull(WeightedRandom.pick(Arrays.asList("only"), s -> 1));
        assertNull(WeightedRandom.pick(Arrays.asList(), s -> 1));
    }
}
