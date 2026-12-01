package com.fugs.eat.util;

import java.util.regex.Pattern;

/**
 * 联系方式识别：手机号、URL、QQ/微信关键词、连续 5 位以上数字。
 * 漂流瓶严格拦截；评价渠道允许价格、日期等连续数字，只查手机号/URL/关键词。
 */
public final class ContactInfoDetector {

    private static final Pattern PHONE = Pattern.compile("(?<!\\d)1[3-9]\\d{9}(?!\\d)");
    private static final Pattern URL = Pattern.compile("(?i)(https?://|www\\.)\\S+");
    private static final Pattern KEYWORD = Pattern.compile(
            "(?i)(qq|微信|vx|wx|加我|私聊|手机号|手机号码|电话|二维码|公众号|扫码)");
    private static final Pattern LONG_DIGITS = Pattern.compile("\\d{5,}");

    public static boolean contains(String text) {
        return contains(text, false);
    }

    /**
     * @param allowLongDigits true 时不把连续数字当联系方式，用于评价里的价格/日期/楼层
     */
    public static boolean contains(String text, boolean allowLongDigits) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        String compact = text.replaceAll("\\s+", "");
        return PHONE.matcher(compact).find()
                || URL.matcher(compact).find()
                || KEYWORD.matcher(compact).find()
                || (!allowLongDigits && LONG_DIGITS.matcher(compact).find());
    }

    private ContactInfoDetector() {
    }
}
