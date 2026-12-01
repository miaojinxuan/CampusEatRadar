package com.fugs.eat.moderation;

import com.fugs.eat.util.ContactInfoDetector;
import com.fugs.eat.util.SensitiveWordFilter;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 纯函数规则引擎：输入原文与上下文，输出风险分与命中项。
 * 不依赖 Spring，便于单测和压测。
 */
public final class ModerationRuleEngine {

    private static final List<String> PLATFORM_WORDS = Arrays.asList(
            "抖音", "小红书", "闲鱼", "淘宝", "美团", "拼多多", "快手");

    private static final List<String> GROUP_WORDS = Arrays.asList(
            "进群", "加群", "私聊", "私我", "dd", "扣1", "拉群");

    private static final List<String> PRAISE_WORDS = Arrays.asList(
            "好评", "五星", "推荐", "下次还来", "太好吃了", "yyds");

    private static final List<String> TASTE_WORDS = Arrays.asList(
            "拼桌", "早八", "减脂", "夜宵", "推荐", "性价比", "分量", "口味", "卫生");

    private static final Pattern SPAM_SYMBOLS = Pattern.compile("([!?！？.。,，~～…])\\1{4,}");
    private static final Pattern DIGIT_GROUPS = Pattern.compile("\\d+");

    private ModerationRuleEngine() {
    }

    public static ModerationResult evaluate(String raw, String normalized, ModerationContext ctx) {
        ModerationResult result = new ModerationResult();
        result.setEngineVersion("r1");
        if (normalized == null || normalized.isEmpty()) {
            result.setScore(0);
            return result;
        }

        boolean allowLongDigits = ctx != null && ctx.getTargetType() != null
                && ctx.getTargetType().isReviewChannel();
        int score = 0;
        boolean hard = false;

        if (ContactInfoDetector.contains(raw, allowLongDigits)) {
            result.addHit("联系方式/外链", 100, true);
            hard = true;
        }
        if (SensitiveWordFilter.containsHard(normalized)) {
            result.addHit("违规词", 100, true);
            hard = true;
        }

        if (SensitiveWordFilter.containsSoft(normalized)) {
            result.addHit("广告交易词", 35, false);
            score += 35;
        }
        if (containsAny(normalized, PLATFORM_WORDS)) {
            result.addHit("站外平台", 20, false);
            score += 20;
        }
        if (containsAny(normalized, GROUP_WORDS)) {
            result.addHit("拉群私聊", 40, false);
            score += 40;
        }
        if (normalized.length() < 4) {
            result.addHit("异常短文本", 10, false);
            score += 10;
        }
        if (SPAM_SYMBOLS.matcher(normalized).find()) {
            result.addHit("刷屏符号", 10, false);
            score += 10;
        }
        if (!allowLongDigits && digitGroups(normalized) >= 3) {
            result.addHit("数字异常", 15, false);
            score += 15;
        }
        if (ctx != null && ctx.getTargetType() == ModerationTargetType.REVIEW
                && normalized.length() < 40 && praiseCount(normalized) >= 2) {
            result.addHit("模板化好评", 15, false);
            score += 15;
        }

        if (ctx != null) {
            if (ctx.getAccountAgeDays() < 3) {
                result.addHit("新账号", 15, false);
                score += 15;
            } else if (ctx.getAccountAgeDays() < 7) {
                result.addHit("新账号", 10, false);
                score += 10;
            }
            if (ctx.getCredit() < 80) {
                result.addHit("低信用", 20, false);
                score += 20;
                if (ctx.getCredit() < 60) {
                    result.addHit("信用极低", 10, false);
                    score += 10;
                }
            }
            if (ctx.getRecentViolations() > 0) {
                int add = Math.min(ctx.getRecentViolations(), 2) * 20;
                result.addHit("历史违规", add, false);
                score += add;
            }
            if (ctx.getRecentPosts() > 3) {
                result.addHit("发布过快", 15, false);
                score += 15;
            }
            if (ctx.isExactDuplicate()) {
                result.addHit("完全重复", 100, false);
                score += 100;
            }

            if (containsPositive(normalized, ctx)) {
                result.addHit("命中食堂/菜品", -10, false);
                score -= 10;
            }
        }
        if (containsAny(normalized, TASTE_WORDS)) {
            result.addHit("干饭场景词", -5, false);
            score -= 5;
        }
        if (normalized.length() >= 15 && normalized.length() <= 80
                && !ContactInfoDetector.contains(raw, true)) {
            result.addHit("长度合理", -5, false);
            score -= 5;
        }

        if (score < 0) {
            score = 0;
        }
        if (score > 100) {
            score = 100;
        }
        result.setScore(hard ? 100 : score);
        return result;
    }

    private static boolean containsAny(String text, List<String> words) {
        for (String word : words) {
            if (text.contains(word)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsPositive(String text, ModerationContext ctx) {
        if (ctx.getPositiveWords() == null) {
            return false;
        }
        for (String word : ctx.getPositiveWords()) {
            if (word != null && word.length() >= 2 && text.contains(word.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private static int digitGroups(String text) {
        Matcher matcher = DIGIT_GROUPS.matcher(text);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    private static int praiseCount(String text) {
        int count = 0;
        for (String word : PRAISE_WORDS) {
            if (text.contains(word)) {
                count++;
            }
        }
        return count;
    }
}
