package com.fugs.eat.util;

import java.security.SecureRandom;
import java.util.UUID;

/**
 * Token 工具：CSRF、幂等键、随机盐。
 */
public final class TokenUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private TokenUtil() {
    }

    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static String randomHex(int bytes) {
        if (bytes <= 0) {
            return "";
        }
        byte[] buffer = new byte[bytes];
        RANDOM.nextBytes(buffer);
        char[] chars = new char[bytes * 2];
        for (int i = 0; i < buffer.length; i++) {
            int value = buffer[i] & 0xFF;
            chars[i * 2] = HEX[value >>> 4];
            chars[i * 2 + 1] = HEX[value & 0x0F];
        }
        return new String(chars);
    }

    public static String csrfToken() {
        return randomHex(16);
    }
}
