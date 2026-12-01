package com.fugs.eat.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 校园社区敏感词过滤。
 * <p>硬词命中直接拒绝；软词（广告/交易）只交给审核引擎加分，避免“兼职推荐”这类正常内容被一刀切。</p>
 */
public final class SensitiveWordFilter {

    /** 色情、赌博、毒品、诈骗、代考、人身威胁：命中即硬阻断。 */
    private static final Set<String> HARD_WORDS = new HashSet<>(Arrays.asList(
            "约炮", "裸聊", "招嫖", "包夜", "一夜情", "色情",
            "赌博", "博彩", "赌球", "六合彩",
            "毒品", "冰毒", "大麻",
            "刷单", "代考", "替考", "贷款", "套现",
            "砍人", "弄死", "人肉", "开盒"
    ));

    /** 广告、交易、拉群等软信号，由审核引擎按分值处理。 */
    private static final Set<String> SOFT_WORDS = new HashSet<>(Arrays.asList(
            "兼职", "招人", "出售", "付费", "上门", "代购",
            "优惠券", "返现", "拼单", "进群", "加群"
    ));

    /** 兼容旧调用：硬词或软词命中都返回 true。 */
    public static boolean contains(String text) {
        String lower = lower(text);
        return lower != null && (hit(lower, HARD_WORDS) || hit(lower, SOFT_WORDS));
    }

    /** 硬阻断词。 */
    public static boolean containsHard(String text) {
        String lower = lower(text);
        return lower != null && hit(lower, HARD_WORDS);
    }

    /** 广告/交易软词。 */
    public static boolean containsSoft(String text) {
        String lower = lower(text);
        return lower != null && hit(lower, SOFT_WORDS);
    }

    private static String lower(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        return text.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
    }

    private static boolean hit(String lower, Set<String> words) {
        for (String word : words) {
            if (lower.contains(word)) {
                return true;
            }
        }
        return false;
    }

    private SensitiveWordFilter() {
    }
}
