package com.fugs.eat.algorithm;

import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * M4 验收：贝叶斯能压住“1 条 5 星”，时间衰减能让老评价失权。
 */
public class M4ScoreTest {

    @Test
    public void oneFiveStarLosesToManyFourPointSix() {
        double c = 3.8;
        double m = 10;
        double single = BayesianScore.calc(1, 5.0, c, m);
        double many = BayesianScore.calc(180, 4.6, c, m);

        assertTrue("1 条 5 星不应打过 180 条 4.6 星", single < many);
        assertEquals(3.91, single, 0.01);
        assertEquals(4.56, many, 0.01);
    }

    @Test
    public void oldFiveStarWeighsLessThanYesterdayFourStar() {
        LocalDateTime now = LocalDateTime.of(2026, 11, 28, 12, 0);
        double halfLife = 90;

        double oldWeight = TimeDecay.weight(now.minusDays(180), now, halfLife);
        double newWeight = TimeDecay.weight(now.minusDays(1), now, halfLife);

        assertEquals(0.25, oldWeight, 0.0001);
        assertTrue("半年前的 5 星权重应低于昨天的 4 星",
                oldWeight * 5 < newWeight * 4);
    }

    @Test
    public void weightIsMonotonic() {
        LocalDateTime now = LocalDateTime.of(2026, 11, 28, 12, 0);
        double today = TimeDecay.weight(now, now, 30);
        double monthAgo = TimeDecay.weight(now.minusDays(30), now, 30);
        double twoMonthsAgo = TimeDecay.weight(now.minusDays(60), now, 30);

        assertEquals(1.0, today, 0.0001);
        assertEquals(0.5, monthAgo, 0.0001);
        assertEquals(0.25, twoMonthsAgo, 0.0001);
    }
}
