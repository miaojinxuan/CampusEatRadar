package com.fugs.eat.algorithm;

/**
 * 摇一摇的菜品大类。
 * <p>由档口分类归并而来，只用于短期去重，不落库。</p>
 */
public enum PickType {

    RICE("饭类"),
    NOODLE("面类"),
    HOTPOT("麻辣烫"),
    STIR("小炒"),
    SNACK("小吃"),
    LIGHT("轻食"),
    BREAKFAST("早餐"),
    DRINK("饮品"),
    NIGHT("夜宵"),
    OTHER("其他");

    private final String label;

    PickType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean isDrink() {
        return this == DRINK;
    }
}
