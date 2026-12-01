package com.fugs.eat.common.enums;

/**
 * 评价展示状态：正常 / 折叠 / 置底。
 */
public enum VisibleStatusEnum {

    NORMAL(0, "正常"),
    FOLDED(1, "折叠"),
    BOTTOM(2, "置底");

    private final int code;
    private final String desc;

    VisibleStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static VisibleStatusEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (VisibleStatusEnum status : values()) {
            if (status.code == code) {
                return status;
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
