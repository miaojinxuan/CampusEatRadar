package com.fugs.eat.moderation;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * M15 自动审核规则与阈值单测。
 */
public class M15ModerationTest {

    @Test
    public void hardContactIsRejectedInBottle() {
        ModerationResult result = evaluate("加我微信 13800138000", ModerationTargetType.BOTTLE, ctx(100, 30));
        assertEquals(100, result.getScore());
        assertTrue(hasHard(result));
    }

    @Test
    public void reviewPriceAndFloorAreNotContact() {
        ModerationResult result = evaluate("鸡腿饭 12.5 元，3 号窗口，份量很足", ModerationTargetType.REVIEW, ctx(100, 30));
        assertFalse(hasHard(result));
        assertTrue(result.getScore() < 30);
    }

    @Test
    public void normalDishReviewScoresLow() {
        ModerationResult result = evaluate("二食堂麻辣香锅份量足，推荐给赶早八的同学",
                ModerationTargetType.REVIEW, ctx(100, 30));
        assertFalse(hasHard(result));
        assertTrue(result.getScore() < 30);
    }

    @Test
    public void adWordsAddRisk() {
        ModerationResult result = evaluate("兼职代购优惠券，加群返现", ModerationTargetType.BOTTLE, ctx(100, 30));
        assertTrue(result.getScore() >= 35);
    }

    @Test
    public void newUserGetsExtraRisk() {
        ModerationContext ctx = ctx(100, 2);
        ModerationResult result = evaluate("今天中午吃了鸡腿饭", ModerationTargetType.BOTTLE, ctx);
        assertTrue(result.getScore() >= 15);
    }

    @Test
    public void exactDuplicateTopsScore() {
        ModerationContext ctx = ctx(100, 30);
        ctx.setExactDuplicate(true);
        ModerationResult result = evaluate("今天中午吃了鸡腿饭", ModerationTargetType.BOTTLE, ctx);
        assertEquals(100, result.getScore());
    }

    @Test
    public void policyBoundaries() {
        assertEquals(ModerationDecision.PASS, ModerationDecisionPolicy.decide(
                ModerationTargetType.BOTTLE, 29, false, false, 30, 70));
        assertEquals(ModerationDecision.MANUAL, ModerationDecisionPolicy.decide(
                ModerationTargetType.BOTTLE, 30, false, false, 30, 70));
        assertEquals(ModerationDecision.MANUAL, ModerationDecisionPolicy.decide(
                ModerationTargetType.BOTTLE, 69, false, false, 30, 70));
        assertEquals(ModerationDecision.REJECT, ModerationDecisionPolicy.decide(
                ModerationTargetType.BOTTLE, 70, false, false, 30, 70));
        assertEquals(ModerationDecision.REJECT, ModerationDecisionPolicy.decide(
                ModerationTargetType.BOTTLE, 0, true, false, 30, 70));
    }

    @Test
    public void newUserTightensBodyAndReply() {
        assertEquals(ModerationDecision.MANUAL, ModerationDecisionPolicy.decide(
                ModerationTargetType.BOTTLE, 0, false, true, 30, 70));
        assertEquals(ModerationDecision.PASS, ModerationDecisionPolicy.decide(
                ModerationTargetType.BOTTLE_REPLY, 19, false, true, 40, 70));
        assertEquals(ModerationDecision.MANUAL, ModerationDecisionPolicy.decide(
                ModerationTargetType.BOTTLE_REPLY, 20, false, true, 40, 70));
    }

    @Test
    public void normalizerUnifiesFullWidthAndHash() {
        String a = ContentNormalizer.normalize("麻辣香锅　好吃！");
        String b = ContentNormalizer.normalize("麻辣香锅好吃!");
        assertEquals(a, b);
        assertEquals(ContentNormalizer.hash(a), ContentNormalizer.hash(b));
    }

    private ModerationResult evaluate(String content, ModerationTargetType type, ModerationContext ctx) {
        ctx.setTargetType(type);
        return ModerationRuleEngine.evaluate(content, ContentNormalizer.normalize(content), ctx);
    }

    private ModerationContext ctx(int credit, int accountAgeDays) {
        ModerationContext ctx = new ModerationContext();
        ctx.setCredit(credit);
        ctx.setAccountAgeDays(accountAgeDays);
        return ctx;
    }

    private boolean hasHard(ModerationResult result) {
        for (ModerationHit hit : result.getHits()) {
            if (hit.isHardBlock()) {
                return true;
            }
        }
        return false;
    }
}
