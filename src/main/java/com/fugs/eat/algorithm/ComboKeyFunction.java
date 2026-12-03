package com.fugs.eat.algorithm;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * 一餐组合键：把 anchor 与 combo_ids 合并、去重、升序，生成稳定的组合键。
 *
 * <p>纯函数。输入顺序不影响结果，例如 anchor=26、combo=3,40 与 anchor=3、
 * combo=26,40 都会得到 3-26-40，保证同一组合只计一次。</p>
 */
public final class ComboKeyFunction {

    private ComboKeyFunction() {
    }

    /**
     * 解析并规范化一餐组合。
     *
     * @param anchorId 主菜 ID，可为空
     * @param comboIds 逗号分隔的搭配菜 ID，可为空
     * @return 去重升序后的菜品 ID；脏数据项直接跳过
     */
    public static List<Long> normalize(Long anchorId, String comboIds) {
        TreeSet<Long> ids = new TreeSet<>();
        if (anchorId != null && anchorId > 0) {
            ids.add(anchorId);
        }
        if (comboIds != null) {
            for (String part : comboIds.split(",")) {
                String trimmed = part.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                try {
                    long id = Long.parseLong(trimmed);
                    if (id > 0) {
                        ids.add(id);
                    }
                } catch (NumberFormatException ignored) {
                    // 脏数据跳过，不影响其他组合
                }
            }
        }
        return new ArrayList<>(ids);
    }

    /** 组合键：升序 ID 用 - 连接；空集合返回空串。 */
    public static String key(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Long id : ids) {
            if (sb.length() > 0) {
                sb.append('-');
            }
            sb.append(id);
        }
        return sb.toString();
    }
}
