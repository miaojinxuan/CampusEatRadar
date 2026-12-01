package com.fugs.eat.common.auth;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * 七天免登录令牌编解码：HMAC 签名 Cookie，不依赖数据库。
 * <p>
 * 格式：{@code v1.base36(userId).base36(过期秒).base64url(HMAC-SHA256)}。
 * 签名材料包含数据库中的密码哈希，因此改密后旧令牌自动失效；
 * 密码哈希本身不写进 Cookie，只参与签名计算。
 * <p>
 * 参考 Spring Security {@code TokenBasedRememberMeServices} 的「用户名 + 过期时间 + 密码 + 签名」思路。
 */
public final class RememberMeCodec {

    private static final String PREFIX = "v1";
    private static final String SEPARATOR = ".";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final int MAX_TOKEN_LENGTH = 256;

    private RememberMeCodec() {
    }

    /** 生成 Cookie 值。 */
    public static String encode(long userId, long expireAtSeconds, String passwordHash, byte[] secret) {
        if (passwordHash == null || secret == null || secret.length == 0) {
            throw new IllegalArgumentException("免登录签名材料不能为空");
        }
        String payload = payload(userId, expireAtSeconds, passwordHash);
        return PREFIX + SEPARATOR + Long.toString(userId, 36)
                + SEPARATOR + Long.toString(expireAtSeconds, 36)
                + SEPARATOR + sign(payload, secret);
    }

    /**
     * 验签并解析。格式错误、版本不符、签名不匹配均返回 null。
     * 过期时间不在这里判断，由调用方比较 {@link Payload#getExpireAtSeconds()}。
     */
    public static Payload decode(String token, String passwordHash, byte[] secret) {
        if (token == null || passwordHash == null || secret == null || secret.length == 0) {
            return null;
        }
        String normalized = token.trim();
        if (normalized.isEmpty() || normalized.length() > MAX_TOKEN_LENGTH) {
            return null;
        }
        String[] parts = normalized.split("\\.");
        if (parts.length != 4 || !PREFIX.equals(parts[0])) {
            return null;
        }
        try {
            long userId = Long.parseLong(parts[1], 36);
            long expireAtSeconds = Long.parseLong(parts[2], 36);
            String expected = sign(payload(userId, expireAtSeconds, passwordHash), secret);
            if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    parts[3].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }
            return new Payload(userId, expireAtSeconds);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 仅解析用户 ID，用于验签前查库；不做签名校验，调用方必须再调用 decode。 */
    public static Long userIdOf(String token) {
        if (token == null) {
            return null;
        }
        String normalized = token.trim();
        if (normalized.isEmpty() || normalized.length() > MAX_TOKEN_LENGTH) {
            return null;
        }
        String[] parts = normalized.split("\\.");
        if (parts.length != 4 || !PREFIX.equals(parts[0])) {
            return null;
        }
        try {
            return Long.parseLong(parts[1], 36);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String payload(long userId, long expireAtSeconds, String passwordHash) {
        return PREFIX + "|" + userId + "|" + expireAtSeconds + "|" + passwordHash;
    }

    private static String sign(String payload, byte[] secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("免登录签名失败", e);
        }
    }

    /** 验签通过后的载荷。 */
    public static final class Payload {

        private final long userId;
        private final long expireAtSeconds;

        private Payload(long userId, long expireAtSeconds) {
            this.userId = userId;
            this.expireAtSeconds = expireAtSeconds;
        }

        public long getUserId() {
            return userId;
        }

        public long getExpireAtSeconds() {
            return expireAtSeconds;
        }
    }
}
