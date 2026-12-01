package com.fugs.eat.common.invite;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;

/**
 * 管理员邀请码编解码：无状态签名码，码本身不入库。
 * <p>
 * 结构：{@code base36(过期秒)-base36(签发人ID)-3位随机-base36(HMAC-SHA256)[后10位]}。
 * 过期时间与签发人编码在码里，验签通过即可取回，实现「不建表也能追溯」。
 * <p>
 * 字符集统一小写，解析时容忍首尾空白、大小写与空格，方便口头播报。
 * 签名比对使用 {@link MessageDigest#isEqual}，避免前缀逐字符泄露。
 */
public final class InviteCodeCodec {

    private static final String SEPARATOR = "-";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    /** 剔除 0/O/1/l/I 等易混淆字符。 */
    private static final char[] NONCE_ALPHABET = "abcdefghjkmnpqrstuvwxyz23456789".toCharArray();
    private static final int NONCE_LENGTH = 3;
    private static final int SIGNATURE_LENGTH = 10;
    private static final int MAX_CODE_LENGTH = 64;
    private static final SecureRandom RANDOM = new SecureRandom();

    private InviteCodeCodec() {
    }

    /**
     * 生成一个码。
     *
     * @param expireAtSeconds 绝对过期时刻（秒）
     * @param issuerId        签发人用户 ID，编码进码里用于审计
     * @param nonce           3 位随机串，区分同秒生成的多个码
     * @param secret          HMAC 密钥，不能为空
     */
    public static String encode(long expireAtSeconds, long issuerId, String nonce, byte[] secret) {
        if (secret == null || secret.length == 0) {
            throw new IllegalArgumentException("邀请码密钥不能为空");
        }
        String payload = Long.toString(expireAtSeconds, 36)
                + SEPARATOR + Long.toString(issuerId, 36)
                + SEPARATOR + nonce;
        return payload + SEPARATOR + sign(payload, secret);
    }

    /**
     * 生成食堂（商家）邀请码：在管理员码基础上多带一个食堂 ID。
     * <p>
     * 结构：{@code base36(过期秒)-base36(签发人ID)-base36(食堂ID)-3位随机-base36(签名)}。
     * 食堂 ID 参与签名，篡改后无法通过验签，避免商家注册到其他食堂。
     */
    public static String encodeCanteen(long expireAtSeconds, long issuerId, int canteenId,
                                       String nonce, byte[] secret) {
        return encodeBound(expireAtSeconds, issuerId, canteenId, nonce, secret);
    }

    /** 旧档口维度入口，语义已切换为“绑定 ID”，保留仅为兼容旧调用。 */
    @Deprecated
    public static String encodeStall(long expireAtSeconds, long issuerId, long stallId,
                                     String nonce, byte[] secret) {
        return encodeBound(expireAtSeconds, issuerId, stallId, nonce, secret);
    }

    private static String encodeBound(long expireAtSeconds, long issuerId, long boundId,
                                      String nonce, byte[] secret) {
        if (secret == null || secret.length == 0) {
            throw new IllegalArgumentException("邀请码密钥不能为空");
        }
        String payload = Long.toString(expireAtSeconds, 36)
                + SEPARATOR + Long.toString(issuerId, 36)
                + SEPARATOR + Long.toString(boundId, 36)
                + SEPARATOR + nonce;
        return payload + SEPARATOR + sign(payload, secret);
    }

    /**
     * 解析并验签。格式错误、签名不匹配、超过长度上限均返回 null，调用方统一按「无效」处理。
     * 过期判断不在这里做，由调用方比较 {@link Payload#getExpireAtSeconds()}。
     */
    public static Payload decode(String code, byte[] secret) {
        if (code == null || secret == null || secret.length == 0) {
            return null;
        }
        String normalized = code.trim().toLowerCase(Locale.ROOT).replace(" ", "");
        if (normalized.isEmpty() || normalized.length() > MAX_CODE_LENGTH) {
            return null;
        }
        String[] parts = normalized.split(SEPARATOR);
        // 四段为管理员码，五段为食堂商家码（多一个食堂 ID）
        if (parts.length != 4 && parts.length != 5) {
            return null;
        }
        int nonceIndex = parts.length - 2;
        StringBuilder payloadBuilder = new StringBuilder();
        for (int i = 0; i <= nonceIndex; i++) {
            if (i > 0) {
                payloadBuilder.append(SEPARATOR);
            }
            payloadBuilder.append(parts[i]);
        }
        String payload = payloadBuilder.toString();
        String expected = sign(payload, secret);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                parts[parts.length - 1].getBytes(StandardCharsets.UTF_8))) {
            return null;
        }
        try {
            long expireAtSeconds = Long.parseLong(parts[0], 36);
            long issuerId = Long.parseLong(parts[1], 36);
            Long boundId = parts.length == 5 ? Long.parseLong(parts[2], 36) : null;
            String nonce = parts[nonceIndex];
            if (nonce.length() != NONCE_LENGTH) {
                return null;
            }
            String role = boundId == null ? "ADMIN" : "STALL";
            return new Payload(expireAtSeconds, issuerId, nonce, role, boundId);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 生成 3 位随机串，字符集已剔除易混淆字符。 */
    public static String randomNonce() {
        StringBuilder sb = new StringBuilder(NONCE_LENGTH);
        for (int i = 0; i < NONCE_LENGTH; i++) {
            sb.append(NONCE_ALPHABET[RANDOM.nextInt(NONCE_ALPHABET.length)]);
        }
        return sb.toString();
    }

    /** HMAC-SHA256 后转 base36，取后 10 位；不足左侧补 0，保证签名段定长。 */
    static String sign(String payload, byte[] secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String raw = new BigInteger(1, digest).toString(36);
            if (raw.length() > SIGNATURE_LENGTH) {
                return raw.substring(raw.length() - SIGNATURE_LENGTH);
            }
            StringBuilder sb = new StringBuilder(SIGNATURE_LENGTH);
            for (int i = raw.length(); i < SIGNATURE_LENGTH; i++) {
                sb.append('0');
            }
            return sb.append(raw).toString();
        } catch (Exception e) {
            // 算法固定存在，正常情况下不会走到这里；密钥非法时直接暴露为无效码。
            throw new IllegalStateException("邀请码签名失败", e);
        }
    }

    /** 验签通过后的明文载荷。 */
    public static final class Payload {

        private final long expireAtSeconds;
        private final long issuerId;
        private final String nonce;
        private final String role;
        private final Long boundId;

        private Payload(long expireAtSeconds, long issuerId, String nonce, String role, Long boundId) {
            this.expireAtSeconds = expireAtSeconds;
            this.issuerId = issuerId;
            this.nonce = nonce;
            this.role = role;
            this.boundId = boundId;
        }

        public long getExpireAtSeconds() {
            return expireAtSeconds;
        }

        public long getIssuerId() {
            return issuerId;
        }

        public String getNonce() {
            return nonce;
        }

        /** ADMIN 或 STALL。 */
        public String getRole() {
            return role;
        }

        /** 商家码绑定的食堂 ID，管理员码为 null。 */
        public Integer getCanteenId() {
            return boundId == null ? null : boundId.intValue();
        }

        public boolean isCanteen() {
            return boundId != null;
        }

        /** 旧档口语义，仅兼容保留。 */
        @Deprecated
        public Long getStallId() {
            return boundId;
        }

        @Deprecated
        public boolean isStall() {
            return boundId != null;
        }

        /** 批次号：取随机段大写，用于日志检索。 */
        public String getBatch() {
            return nonce.toUpperCase(Locale.ROOT);
        }
    }
}
