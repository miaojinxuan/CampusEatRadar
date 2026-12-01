package com.fugs.eat.moderation;

/**
 * 审核来源。
 */
public enum ModerationSource {

    AUTO(1, "自动"),
    MANUAL(2, "人工"),
    APPEAL(3, "申诉"),
    SAMPLE(4, "抽样");

    private final int code;
    private final String desc;

    ModerationSource(int code, String desc) {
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
