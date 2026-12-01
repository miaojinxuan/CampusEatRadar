package com.fugs.eat.algorithm;

import java.util.ArrayList;
import java.util.List;

/**
 * 标签规范化：纯函数，无 Spring 依赖，便于单测。
 * <p>
 * 规则：去首尾空白 → 全角转半角 → 英文小写 → 去掉 #、空白与常见分隔符。
 * 规范化结果为空时返回 null，调用方按参数错误处理。
 */
public final class TagNormalizer {

    private static final int MAX_LENGTH = 20;

    private TagNormalizer() {
    }

    /**
     * 拆分逗号/顿号分隔的标签串，逐项 trim 后丢弃空项与超长项。
     * 只做拆分，不做规范化；调用方按需再走 {@link #normalize(String)}。
     */
    public static List<String> split(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null) {
            return result;
        }
        for (String part : raw.split("[,，、]")) {
            String name = part.trim();
            if (!name.isEmpty() && name.length() <= MAX_LENGTH) {
                result.add(name);
            }
        }
        return result;
    }

    public static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            // 全角空格按空白处理
            if (c == '\u3000') {
                continue;
            }
            // 全角 ASCII 转半角
            if (c >= '\uFF01' && c <= '\uFF5E') {
                c = (char) (c - 0xFEE0);
            }
            if (Character.isWhitespace(c) || c == '#' || c == '-' || c == '_'
                    || c == '/' || c == '\\' || c == ',' || c == '\uff0c'
                    || c == '\u3001' || c == '\u00b7') {
                continue;
            }
            sb.append(Character.toLowerCase(c));
        }
        if (sb.length() == 0) {
            return null;
        }
        return sb.length() > MAX_LENGTH ? sb.substring(0, MAX_LENGTH) : sb.toString();
    }
}
