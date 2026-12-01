package com.fugs.eat.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 宝藏投稿查重：名称 + 地址归一化后做 SHA-256。
 * 归一化只做保守处理，避免把不同店误判成同一家。
 */
public final class SpotDedupUtil {

    /** 空白、标点与符号：归一化时全部剔除，避免“店名！”和“店名”被当成两家。 */
    private static final Pattern NOISE = Pattern.compile("[\\s\\p{P}\\p{S}]+");

    /** 常见店铺后缀，归一化时最多剥离 3 层（如“XX小吃店”）。 */
    private static final Pattern SUFFIX = Pattern.compile("(餐厅|小吃|饭店|小馆|商店|店|馆|摊|铺)$");
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private SpotDedupUtil() {
    }

    /**
     * 归一化：NFKC 折叠全半角与兼容字符 → 小写 → 去空白标点 → 循环剥离常见后缀。
     * 只做保守处理，宁可漏判重名，也不把不同门店误合并。
     */
    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String value = Normalizer.normalize(text, Normalizer.Form.NFKC)
                .toLowerCase(Locale.ROOT);
        value = NOISE.matcher(value).replaceAll("");
        // 反复去掉“店/餐厅”等后缀，最多 3 层
        for (int i = 0; i < 3; i++) {
            String next = SUFFIX.matcher(value).replaceFirst("");
            if (next.equals(value)) {
                break;
            }
            value = next;
        }
        return value;
    }

    /**
     * 以 "|" 分隔名称与地址后取 SHA-256，输出十六进制小写串。
     * 分隔符不可省：否则“AB + C”与“A + BC”会拼成同一串造成误判。
     */
    public static String hash(String name, String address) {
        String raw = normalize(name) + "|" + normalize(address);
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(raw.getBytes(StandardCharsets.UTF_8));
            char[] out = new char[digest.length * 2];
            for (int i = 0; i < digest.length; i++) {
                int v = digest[i] & 0xFF;
                out[i * 2] = HEX[v >>> 4];
                out[i * 2 + 1] = HEX[v & 0x0F];
            }
            return new String(out);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
