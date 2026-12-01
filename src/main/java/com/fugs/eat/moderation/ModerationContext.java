package com.fugs.eat.moderation;

import java.util.ArrayList;
import java.util.List;

/**
 * 规则引擎上下文：账号年龄、信用、历史违规、发布频率与正向词。
 */
public class ModerationContext {

    private ModerationTargetType targetType;
    private Long userId;
    private long accountAgeDays;
    private int credit = 100;
    private int recentViolations;
    private int recentPosts;
    private boolean exactDuplicate;
    private final List<String> positiveWords = new ArrayList<>();

    public boolean isNewUser() {
        return accountAgeDays < 7 || credit < 80;
    }

    public ModerationTargetType getTargetType() {
        return targetType;
    }

    public void setTargetType(ModerationTargetType targetType) {
        this.targetType = targetType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public long getAccountAgeDays() {
        return accountAgeDays;
    }

    public void setAccountAgeDays(long accountAgeDays) {
        this.accountAgeDays = accountAgeDays;
    }

    public int getCredit() {
        return credit;
    }

    public void setCredit(int credit) {
        this.credit = credit;
    }

    public int getRecentViolations() {
        return recentViolations;
    }

    public void setRecentViolations(int recentViolations) {
        this.recentViolations = recentViolations;
    }

    public int getRecentPosts() {
        return recentPosts;
    }

    public void setRecentPosts(int recentPosts) {
        this.recentPosts = recentPosts;
    }

    public boolean isExactDuplicate() {
        return exactDuplicate;
    }

    public void setExactDuplicate(boolean exactDuplicate) {
        this.exactDuplicate = exactDuplicate;
    }

    public List<String> getPositiveWords() {
        return positiveWords;
    }
}
