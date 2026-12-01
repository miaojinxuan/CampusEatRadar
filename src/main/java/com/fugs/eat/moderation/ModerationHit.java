package com.fugs.eat.moderation;

/**
 * 单条规则命中结果，用于后台解释与规则统计。
 */
public class ModerationHit {

    private final String rule;
    private final int score;
    private final boolean hardBlock;

    public ModerationHit(String rule, int score, boolean hardBlock) {
        this.rule = rule;
        this.score = score;
        this.hardBlock = hardBlock;
    }

    public String getRule() {
        return rule;
    }

    public int getScore() {
        return score;
    }

    public boolean isHardBlock() {
        return hardBlock;
    }

    public String toText() {
        return hardBlock ? rule + "(拦截)" : rule + (score >= 0 ? "+" : "") + score;
    }
}
