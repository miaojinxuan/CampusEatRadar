package com.fugs.eat.algorithm;

/**
 * 评价可信度评分：审核风险分、社区反馈、信用分与账号年龄。
 *
 * <pre>
 * trust = 100 - 0.5 * risk_score - 15 * (report_cnt &gt; 0)
 *       + 5 * (useful_cnt &gt;= 3) + 0.2 * (credit - 100)
 * </pre>
 *
 * 注册不足 N 天标记“新用户”，不直接负分。纯函数。
 */
public final class ReviewTrustFunction {

    public static final String LEVEL_TRUSTED = "trusted";
    public static final String LEVEL_NORMAL = "normal";
    public static final String LEVEL_DISPUTED = "disputed";
    public static final String LEVEL_NEW = "new";

    private ReviewTrustFunction() {
    }

    public static int score(Integer riskScore, int reportCnt, int usefulCnt, int credit) {
        double risk = riskScore == null ? 0 : riskScore;
        double value = 100
                - 0.5 * risk
                - (reportCnt > 0 ? 15 : 0)
                + (usefulCnt >= 3 ? 5 : 0)
                + 0.2 * (credit - 100);
        if (value < 0) {
            return 0;
        }
        return (int) Math.min(100, Math.round(value));
    }

    /**
     * 等级：注册不足 newUserDays 天优先标记新用户；
     * 否则按分数分为可信 / 正常 / 争议。
     */
    public static String level(int score, Integer registerDays, int newUserDays,
                               int trustedThreshold, int disputedThreshold) {
        int days = registerDays == null ? 999 : registerDays;
        if (days < newUserDays) {
            return LEVEL_NEW;
        }
        if (score >= trustedThreshold) {
            return LEVEL_TRUSTED;
        }
        if (score >= disputedThreshold) {
            return LEVEL_NORMAL;
        }
        return LEVEL_DISPUTED;
    }

    public static String label(String level) {
        if (LEVEL_TRUSTED.equals(level)) {
            return "可信";
        }
        if (LEVEL_DISPUTED.equals(level)) {
            return "争议";
        }
        if (LEVEL_NEW.equals(level)) {
            return "新用户";
        }
        return "正常";
    }
}
