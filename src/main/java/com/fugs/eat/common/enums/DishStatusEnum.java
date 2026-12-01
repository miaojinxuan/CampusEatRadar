package com.fugs.eat.common.enums;

/**
 * 菜品状态：1 上架、0 下架、2 售罄。
 */
public enum DishStatusEnum {

    OFF(0, "下架"),
    ON(1, "上架"),
    SOLD_OUT(2, "售罄");

    private final int code;
    private final String desc;

    DishStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static DishStatusEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (DishStatusEnum item : values()) {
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
