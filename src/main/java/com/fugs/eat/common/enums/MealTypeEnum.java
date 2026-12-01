package com.fugs.eat.common.enums;

/**
 * 餐次：1 早餐、2 午餐、3 晚餐、4 夜宵、5 通用。
 */
public enum MealTypeEnum {

    BREAKFAST(1, "早餐"),
    LUNCH(2, "午餐"),
    DINNER(3, "晚餐"),
    NIGHT(4, "夜宵"),
    ALL(5, "通用");

    private final int code;
    private final String desc;

    MealTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static MealTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (MealTypeEnum meal : values()) {
            if (meal.code == code) {
                return meal;
            }
        }
        return null;
    }

    /**
     * 根据当前小时猜一个默认餐次，用于首页默认筛选。
     */
    public static MealTypeEnum guessByHour(int hour) {
        if (hour >= 5 && hour < 10) {
            return BREAKFAST;
        }
        if (hour >= 10 && hour < 15) {
            return LUNCH;
        }
        if (hour >= 15 && hour < 20) {
            return DINNER;
        }
        return NIGHT;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
