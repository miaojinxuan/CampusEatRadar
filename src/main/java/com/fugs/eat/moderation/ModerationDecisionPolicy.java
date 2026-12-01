package com.fugs.eat.moderation;

/**
 * 分渠道阈值策略：硬阻断优先，其次驳回线，最后自动通过线；新用户收紧。
 */
public final class ModerationDecisionPolicy {

    private ModerationDecisionPolicy() {
    }

    public static ModerationDecision decide(ModerationTargetType type, int score,
                                            boolean hardBlock, boolean newUser,
                                            int pass, int reject) {
        if (hardBlock) {
            return ModerationDecision.REJECT;
        }
        if (score >= reject) {
            return ModerationDecision.REJECT;
        }
        int effectivePass = pass;
        if (newUser) {
            int newUserPass = type == ModerationTargetType.BOTTLE_REPLY
                    || type == ModerationTargetType.REVIEW_REPLY ? 20 : 0;
            effectivePass = Math.min(pass, newUserPass);
        }
        return score < effectivePass ? ModerationDecision.PASS : ModerationDecision.MANUAL;
    }
}
