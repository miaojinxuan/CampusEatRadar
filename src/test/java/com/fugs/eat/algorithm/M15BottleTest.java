package com.fugs.eat.algorithm;

import com.fugs.eat.util.ContactInfoDetector;
import com.fugs.eat.util.SensitiveWordFilter;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * M15 漂流瓶口径单测：分发权重、Top3、联系方式与敏感词。
 */
public class M15BottleTest {

    @Test
    public void sameCanteenAndTagsScoreHigher() {
        BottleDistributor.Context ctx = context();
        BottleDistributor.Candidate same = candidate(1L, "二食堂",
                Arrays.asList("麻辣", "吃辣"), 0, 0, 1);
        BottleDistributor.Candidate other = candidate(2L, "三食堂",
                Arrays.asList("清淡"), 0, 0, 2);
        double sameScore = BottleDistributor.score(same, ctx, 0);
        double otherScore = BottleDistributor.score(other, ctx, 0);
        assertTrue(sameScore > otherScore);
        // 同食堂 3 + 共同标签 2×2 + 24h 内 2 + 同时段 1
        assertEquals(10.0, sameScore, 0.001);
    }

    @Test
    public void unansweredManyPicksGetsBonus() {
        BottleDistributor.Context ctx = context();
        BottleDistributor.Candidate candidate = candidate(3L, "一食堂",
                new ArrayList<>(), 0, 3, 26);
        double score = BottleDistributor.score(candidate, ctx, 0);
        // 无人回应 1.5；26 小时前不再有新鲜度，10 点与 12 点也不同时段
        assertEquals(1.5, score, 0.001);
    }

    @Test
    public void rankKeepsTopThree() {
        List<BottleDistributor.Candidate> list = new ArrayList<>();
        for (long i = 1; i <= 6; i++) {
            list.add(candidate(i, i == 1 ? "二食堂" : "三食堂",
                    i == 1 ? Arrays.asList("麻辣", "吃辣") : new ArrayList<>(), 0, 0, 2));
        }
        BottleDistributor.Context ctx = context();
        List<BottleDistributor.Candidate> top = BottleDistributor.rank(list, ctx, 42L);
        assertEquals(3, top.size());
        assertEquals(Long.valueOf(1L), top.get(0).getBottleId());
    }

    @Test
    public void contactInfoDetection() {
        assertTrue(ContactInfoDetector.contains("加我微信 13800138000"));
        assertTrue(ContactInfoDetector.contains("QQ 12345678"));
        assertTrue(ContactInfoDetector.contains("看这个 https://example.com"));
        assertTrue(ContactInfoDetector.contains("电话 13800138000"));
        assertFalse(ContactInfoDetector.contains("周五中午二食堂麻辣香锅，有人拼桌吗？"));
        assertFalse(ContactInfoDetector.contains("9.9 元的鸡腿饭很划算"));
    }

    @Test
    public void sensitiveWordDetection() {
        assertTrue(SensitiveWordFilter.contains("兼职刷单加我"));
        assertTrue(SensitiveWordFilter.contains("博彩网站"));
        assertFalse(SensitiveWordFilter.contains("推荐三食堂的番茄鸡蛋面"));
    }

    private BottleDistributor.Context context() {
        BottleDistributor.Context ctx = new BottleDistributor.Context();
        ctx.setNow(LocalDateTime.of(2026, 11, 29, 12, 0));
        ctx.setViewerCanteenName("二食堂");
        ctx.setViewerTags(new HashSet<>(Arrays.asList("麻辣", "吃辣")));
        return ctx;
    }

    private BottleDistributor.Candidate candidate(long id, String canteen, List<String> tags,
                                                  int replyCnt, int pickCnt, int hoursAgo) {
        BottleDistributor.Candidate candidate = new BottleDistributor.Candidate();
        candidate.setBottleId(id);
        candidate.setCanteenName(canteen);
        candidate.setTags(tags);
        candidate.setReplyCnt(replyCnt);
        candidate.setPickCnt(pickCnt);
        candidate.setCreateTime(LocalDateTime.of(2026, 11, 29, 12, 0).minusHours(hoursAgo));
        return candidate;
    }
}
