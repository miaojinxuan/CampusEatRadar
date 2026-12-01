package com.fugs.eat.common.constant;

/**
 * 校外宝藏字典。数据库存数字，页面展示中文。
 */
public final class SpotConstants {

    public static final String[] CATEGORY_LABELS =
            {"", "小吃", "正餐", "面食", "饮品", "甜品", "其他"};

    public static final String[] AREA_LABELS =
            {"", "校内", "校外周边", "外卖"};

    public static final String[] STATUS_LABELS =
            {"待审核", "已发布", "已驳回", "已合并", "已下线"};

    private SpotConstants() {
    }

    public static String categoryDesc(Integer category) {
        return label(CATEGORY_LABELS, category);
    }

    public static String areaDesc(Integer areaType) {
        return label(AREA_LABELS, areaType);
    }

    public static String statusDesc(Integer status) {
        return label(STATUS_LABELS, status);
    }

    private static String label(String[] labels, Integer value) {
        if (value == null || value < 0 || value >= labels.length) {
            return "其他";
        }
        return labels[value];
    }
}
