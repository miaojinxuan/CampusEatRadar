package com.fugs.eat.util;

import java.util.regex.Pattern;

/**
 * 敏感信息打码：展示/导出用，入库保留原文用于治理。
 */
public final class MaskUtil {

    private static final Pattern PHONE =
            Pattern.compile("(?<!\\d)(1[3-9]\\d)\\d{4}(\\d{4})(?!\\d)");
    private static final Pattern ID_CARD =
            Pattern.compile("(?<!\\d)(\\d{6})\\d{8}(\\d{3}[\\dXx])(?!\\d)");

    private MaskUtil() {
    }

    public static String maskPhone(String phone) {
        if (isEmpty(phone)) {
            return phone;
        }
        return PHONE.matcher(phone).replaceAll("$1****$2");
    }

    public static String maskIdCard(String idCard) {
        if (isEmpty(idCard)) {
            return idCard;
        }
        return ID_CARD.matcher(idCard).replaceAll("$1********$2");
    }

    public static String maskEmail(String email) {
        if (isEmpty(email)) {
            return email;
        }
        int at = email.indexOf('@');
        if (at <= 0) {
            return email;
        }
        String name = email.substring(0, at);
        String domain = email.substring(at);
        if (name.length() == 1) {
            return "*" + domain;
        }
        return name.charAt(0) + "***" + domain;
    }

    /**
     * 对一段文本里的手机号、身份证号打码。
     */
    public static String maskSensitive(String text) {
        if (isEmpty(text)) {
            return text;
        }
        String masked = PHONE.matcher(text).replaceAll("$1****$2");
        return ID_CARD.matcher(masked).replaceAll("$1********$2");
    }

    private static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}
