package com.fugs.eat.algorithm;

/**
 * 档口分类到摇一摇大类的映射。
 * <p>只读档口已有分类，不新增数据库字段。</p>
 */
public final class PickTypeResolver {

    private PickTypeResolver() {
    }

    public static PickType resolve(String category) {
        if (category == null) {
            return PickType.OTHER;
        }
        String value = category.trim();
        if (value.isEmpty()) {
            return PickType.OTHER;
        }
        if (containsAny(value, "饮品", "奶茶", "咖啡", "果汁", "饮料")) {
            return PickType.DRINK;
        }
        if (containsAny(value, "麻辣烫", "火锅", "冒菜")) {
            return PickType.HOTPOT;
        }
        if (containsAny(value, "盖饭", "炒饭", "拌饭", "便当", "盖浇饭", "煲仔饭")) {
            return PickType.RICE;
        }
        if (containsAny(value, "面", "米线", "粉", "馄饨", "饺子")) {
            return PickType.NOODLE;
        }
        if (containsAny(value, "小炒", "炒菜", "快餐", "套餐")) {
            return PickType.STIR;
        }
        if (containsAny(value, "小吃", "烧烤", "炸", "卤")) {
            return PickType.SNACK;
        }
        if (containsAny(value, "轻食", "沙拉", "减脂")) {
            return PickType.LIGHT;
        }
        if (containsAny(value, "早餐", "早点")) {
            return PickType.BREAKFAST;
        }
        if (containsAny(value, "夜宵", "宵夜")) {
            return PickType.NIGHT;
        }
        return PickType.OTHER;
    }

    private static boolean containsAny(String value, String... keys) {
        for (String key : keys) {
            if (value.contains(key)) {
                return true;
            }
        }
        return false;
    }
}
