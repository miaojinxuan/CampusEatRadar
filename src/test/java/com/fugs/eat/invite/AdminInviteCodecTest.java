package com.fugs.eat.invite;

import com.fugs.eat.common.invite.InviteCodeCodec;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * 管理员邀请码编解码单测：不依赖 Spring 与数据库。
 */
public class AdminInviteCodecTest {

    private static final byte[] SECRET = "unit-test-secret-0123456789abcdef"
            .getBytes(StandardCharsets.UTF_8);
    private static final byte[] OTHER_SECRET = "another-secret-0123456789abcdef"
            .getBytes(StandardCharsets.UTF_8);

    @Test
    public void roundTripKeepsPayload() {
        long expireAt = 1893456000L;
        String nonce = InviteCodeCodec.randomNonce();
        String code = InviteCodeCodec.encode(expireAt, 7L, nonce, SECRET);

        InviteCodeCodec.Payload payload = InviteCodeCodec.decode(code, SECRET);
        assertNotNull(payload);
        assertEquals(expireAt, payload.getExpireAtSeconds());
        assertEquals(7L, payload.getIssuerId());
        assertEquals(nonce, payload.getNonce());
        assertEquals(nonce.toUpperCase(), payload.getBatch());
    }

    @Test
    public void wrongSecretIsRejected() {
        String code = InviteCodeCodec.encode(1893456000L, 7L, "ab2", SECRET);
        assertNull(InviteCodeCodec.decode(code, OTHER_SECRET));
    }

    @Test
    public void tamperedCodeIsRejected() {
        String code = InviteCodeCodec.encode(1893456000L, 7L, "ab2", SECRET);
        char last = code.charAt(code.length() - 1);
        String tampered = code.substring(0, code.length() - 1) + (last == '0' ? '1' : '0');
        assertNull(InviteCodeCodec.decode(tampered, SECRET));
    }

    @Test
    public void caseWhitespaceAndSpacesAreTolerated() {
        String code = InviteCodeCodec.encode(1893456000L, 7L, "ab2", SECRET);
        String input = "  " + code.toUpperCase() + "  ";
        assertNotNull(InviteCodeCodec.decode(input, SECRET));
    }

    @Test
    public void malformedInputsReturnNull() {
        assertNull(InviteCodeCodec.decode(null, SECRET));
        assertNull(InviteCodeCodec.decode("", SECRET));
        assertNull(InviteCodeCodec.decode("abc", SECRET));
        assertNull(InviteCodeCodec.decode("a-b-c-d-e", SECRET));
        assertNull(InviteCodeCodec.decode("zzzz-1-ab2-0000000000", SECRET));
        assertNull(InviteCodeCodec.decode("abc", null));
    }

    @Test
    public void expiredCodeStillDecodesButExpiryIsInPast() {
        long pastExpireAt = 1000L;
        String code = InviteCodeCodec.encode(pastExpireAt, 9L, "xy8", SECRET);
        InviteCodeCodec.Payload payload = InviteCodeCodec.decode(code, SECRET);
        assertNotNull(payload);
        assertTrue(payload.getExpireAtSeconds() < System.currentTimeMillis() / 1000L);
    }

    @Test
    public void nonceUsesSafeAlphabetAndFixedLength() {
        String allowed = "abcdefghjkmnpqrstuvwxyz23456789";
        for (int i = 0; i < 100; i++) {
            String nonce = InviteCodeCodec.randomNonce();
            assertEquals(3, nonce.length());
            for (int j = 0; j < nonce.length(); j++) {
                assertTrue(allowed.indexOf(nonce.charAt(j)) >= 0);
            }
        }
    }

    @Test
    public void generatedCodeFitsFormLimit() {
        String code = InviteCodeCodec.encode(1893456000L, 999999L, "ab2", SECRET);
        assertTrue(code.length() <= 64);
    }

    @Test
    public void adminCodeCarriesAdminRoleWithoutStall() {
        String code = InviteCodeCodec.encode(1893456000L, 7L, "ab2", SECRET);
        InviteCodeCodec.Payload payload = InviteCodeCodec.decode(code, SECRET);
        assertNotNull(payload);
        assertEquals("ADMIN", payload.getRole());
        assertNull(payload.getStallId());
    }

    @Test
    public void stallCodeRoundTripKeepsStallId() {
        String code = InviteCodeCodec.encodeStall(1893456000L, 7L, 42L, "cd4", SECRET);
        InviteCodeCodec.Payload payload = InviteCodeCodec.decode(code, SECRET);
        assertNotNull(payload);
        assertEquals("STALL", payload.getRole());
        assertEquals(Long.valueOf(42L), payload.getStallId());
        assertEquals(7L, payload.getIssuerId());
        assertEquals("cd4", payload.getNonce());
    }

    @Test
    public void tamperedStallIdIsRejected() {
        String code = InviteCodeCodec.encodeStall(1893456000L, 7L, 42L, "cd4", SECRET);
        String[] parts = code.split("-");
        // 把档口 ID 段从 42(16) 改成别的值，签名不再匹配
        parts[2] = "17";
        assertNull(InviteCodeCodec.decode(String.join("-", parts), SECRET));
    }
}
