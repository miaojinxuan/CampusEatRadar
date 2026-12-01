package com.fugs.eat.algorithm;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * 漂流瓶分发纯函数：同食堂 ×3、共同标签 ×2/个、同时段 ±1h ×1、
 * 24 小时内 ×2、被捞 ≥3 次且 0 回应 ×1.5，最后加 0~1 随机扰动。
 */
public final class BottleDistributor {

    public static final int BATCH_SIZE = 3;

    public static List<Candidate> rank(List<Candidate> candidates, Context context, long seed) {
        if (candidates == null || candidates.isEmpty()) {
            return new ArrayList<>();
        }
        Random random = new Random(seed);
        List<Scored> scored = new ArrayList<>();
        for (Candidate candidate : candidates) {
            scored.add(new Scored(candidate, score(candidate, context, random.nextDouble())));
        }
        scored.sort((a, b) -> Double.compare(b.score, a.score));
        List<Candidate> result = new ArrayList<>();
        for (int i = 0; i < scored.size() && i < BATCH_SIZE; i++) {
            result.add(scored.get(i).candidate);
        }
        return result;
    }

    public static double score(Candidate candidate, Context context, double random) {
        double score = random;
        if (context.getViewerCanteenName() != null && context.getViewerCanteenName().isEmpty() == false
                && context.getViewerCanteenName().equals(candidate.getCanteenName())) {
            score += 3;
        }
        if (context.getViewerTags() != null && candidate.getTags() != null) {
            for (String tag : candidate.getTags()) {
                if (context.getViewerTags().contains(tag)) {
                    score += 2;
                }
            }
        }
        if (candidate.getCreateTime() != null && context.getNow() != null) {
            if (Duration.between(candidate.getCreateTime(), context.getNow()).toHours() <= 24) {
                score += 2;
            }
            int diff = Math.abs(candidate.getCreateTime().getHour() - context.getNow().getHour());
            diff = Math.min(diff, 24 - diff);
            if (diff <= 1) {
                score += 1;
            }
        }
        if (candidate.getReplyCnt() != null && candidate.getReplyCnt() == 0
                && candidate.getPickCnt() >= 3) {
            score += 1.5;
        }
        return score;
    }

    @lombok.Data
    public static class Candidate {
        private Long bottleId;
        private String canteenName;
        private List<String> tags = Collections.emptyList();
        private Integer replyCnt;
        private int pickCnt;
        private LocalDateTime createTime;
    }

    @lombok.Data
    public static class Context {
        private String viewerCanteenName;
        private Set<String> viewerTags = Collections.emptySet();
        private LocalDateTime now;
    }

    private static final class Scored {
        private final Candidate candidate;
        private final double score;

        private Scored(Candidate candidate, double score) {
            this.candidate = candidate;
            this.score = score;
        }
    }

    private BottleDistributor() {
    }
}
