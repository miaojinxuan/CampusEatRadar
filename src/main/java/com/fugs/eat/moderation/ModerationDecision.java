package com.fugs.eat.moderation;

/**
 * 三档审核决策。
 */
public enum ModerationDecision {

    PASS(1, "自动通过"),
    MANUAL(2, "转人工"),
    REJECT(3, "自动驳回");

    private final int code;
    private final String desc;

    ModerationDecision(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
