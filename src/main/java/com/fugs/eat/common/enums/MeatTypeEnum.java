package com.fugs.eat.common.enums;

/**
 * 荤素：1 纯素、2 荤素、3 纯荤。
 */
public enum MeatTypeEnum {

    VEG(1, "纯素"),
    MIXED(2, "荤素"),
    MEAT(3, "纯荤");

    private final int code;
    private final String desc;

    MeatTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static MeatTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (MeatTypeEnum item : values()) {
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
