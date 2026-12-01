package com.fugs.eat.common.enums;

/**
 * 辣度：0 不辣、1 微辣、2 中辣、3 特辣。
 */
public enum SpicyLevelEnum {

    NONE(0, "不辣"),
    MILD(1, "微辣"),
    MEDIUM(2, "中辣"),
    HOT(3, "特辣");

    private final int code;
    private final String desc;

    SpicyLevelEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static SpicyLevelEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SpicyLevelEnum item : values()) {
            if (item.code == code) {
                return item;
            }
        }
        return null;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
