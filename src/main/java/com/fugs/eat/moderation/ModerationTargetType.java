package com.fugs.eat.moderation;

/**
 * 自动审核目标类型，与 content_moderation.target_type 保持一致。
 */
public enum ModerationTargetType {

    BOTTLE(1, "漂流瓶正文"),
    BOTTLE_REPLY(2, "瓶回应"),
    REVIEW(3, "评价"),
    REVIEW_REPLY(4, "评价回复"),
    BUDDY(5, "饭搭子");

    private final int code;
    private final String desc;

    ModerationTargetType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /** 评价类渠道允许价格、日期等连续数字，不按“联系方式”处理。 */
    public boolean isReviewChannel() {
        return this == REVIEW || this == REVIEW_REPLY;
    }
}
