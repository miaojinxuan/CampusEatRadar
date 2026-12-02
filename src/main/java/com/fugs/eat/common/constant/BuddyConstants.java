package com.fugs.eat.common.constant;

/**
 * 饭搭子与标签字典。数据库存数字，页面展示中文。
 */
public final class BuddyConstants {

    public static final int TARGET_TYPE_DISH = 1;
    public static final int TARGET_TYPE_REVIEW = 2;
    public static final int TARGET_TYPE_SPOT = 3;
    public static final int TARGET_TYPE_BUDDY = 4;
    /** M14 画像趣味标签：target_id 为用户 id */
    public static final int TARGET_TYPE_TASTE = 5;

    /** 菜品角色标签的 scope，系统维护，不在普通标签页新增/改名。 */
    public static final int TAG_SCOPE_DISH_ROLE = 6;

    /** 菜品角色固定名称，与标签字典一一对应。 */
    public static final String DISH_ROLE_STAPLE = "主食";
    public static final String DISH_ROLE_MAIN = "主菜";
    public static final String DISH_ROLE_SIDE = "配菜";
    public static final String DISH_ROLE_DRINK = "饮品";

    public static final String[] ACTIVITY_LABELS = {"", "食堂拼桌", "校外探店", "夜宵", "减脂餐"};
    public static final String[] POST_STATUS_LABELS = {"待审核", "招募中", "已满", "已结束", "已下线"};
    public static final String[] APPLY_STATUS_LABELS = {"待处理", "已通过", "已拒绝", "已取消"};
    public static final String[] TAG_SCOPE_LABELS = {"", "兴趣", "口味", "场景", "通用", "趣味", "菜品角色"};
    public static final String[] TAG_STATUS_LABELS = {"待审", "启用", "禁用"};

    private BuddyConstants() {
    }

    public static String activityDesc(Integer value) {
        return label(ACTIVITY_LABELS, value);
    }

    public static String postStatusDesc(Integer value) {
        return label(POST_STATUS_LABELS, value);
    }

    public static String applyStatusDesc(Integer value) {
        return label(APPLY_STATUS_LABELS, value);
    }

    public static String tagScopeDesc(Integer value) {
        return label(TAG_SCOPE_LABELS, value);
    }

    public static String tagStatusDesc(Integer value) {
        return label(TAG_STATUS_LABELS, value);
    }

    private static String label(String[] labels, Integer value) {
        if (value == null || value < 0 || value >= labels.length) {
            return "";
        }
        return labels[value];
    }
}
