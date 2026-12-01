package com.fugs.eat.auth;

import com.fugs.eat.common.auth.RememberMeCodec;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * 七天免登录令牌单测：验签、改密失效、篡改拒绝、格式容错。
 */
public class RememberMeCodecTest {

    private static final byte[] SECRET = "remember-test-secret-0123456789"
            .getBytes(StandardCharsets.UTF_8);
    private static final String PASSWORD_HASH = "$2a$10$abcdefghijklmnopqrstuv";
    private static final String OTHER_HASH = "$2a$10$zyxwvutsrqponmlkjihgfe";

    @Test
    public void roundTripKeepsUserAndExpiry() {
        long expireAt = 1893456000L;
        String token = RememberMeCodec.encode(19L, expireAt, PASSWORD_HASH, SECRET);

        RememberMeCodec.Payload payload = RememberMeCodec.decode(token, PASSWORD_HASH, SECRET);
        assertNotNull(payload);
        assertEquals(19L, payload.getUserId());
        assertEquals(expireAt, payload.getExpireAtSeconds());
        assertEquals(Long.valueOf(19L), RememberMeCodec.userIdOf(token));
    }

    @Test
    public void passwordChangeInvalidatesToken() {
        String token = RememberMeCodec.encode(19L, 1893456000L, PASSWORD_HASH, SECRET);
        assertNull(RememberMeCodec.decode(token, OTHER_HASH, SECRET));
    }

    @Test
    public void tamperedTokenIsRejected() {
        String token = RememberMeCodec.encode(19L, 1893456000L, PASSWORD_HASH, SECRET);
        char last = token.charAt(token.length() - 1);
        String tampered = token.substring(0, token.length() - 1) + (last == 'A' ? 'B' : 'A');
        assertNull(RememberMeCodec.decode(tampered, PASSWORD_HASH, SECRET));
    }

    @Test
    public void malformedTokenReturnsNull() {
        assertNull(RememberMeCodec.decode(null, PASSWORD_HASH, SECRET));
        assertNull(RememberMeCodec.decode("", PASSWORD_HASH, SECRET));
        assertNull(RememberMeCodec.decode("v1.13.zzz", PASSWORD_HASH, SECRET));
        assertNull(RememberMeCodec.decode("v2.13.abc.def", PASSWORD_HASH, SECRET));
        assertNull(RememberMeCodec.decode("v1.13.lx0k.0000", PASSWORD_HASH, SECRET));
        assertNull(RememberMeCodec.userIdOf("bad-token"));
    }

    @Test
    public void expiredTokenStillDecodesForServiceToCheck() {
        long pastExpireAt = 1000L;
        String token = RememberMeCodec.encode(19L, pastExpireAt, PASSWORD_HASH, SECRET);
        RememberMeCodec.Payload payload = RememberMeCodec.decode(token, PASSWORD_HASH, SECRET);
        assertNotNull(payload);
        assertTrue(payload.getExpireAtSeconds() < System.currentTimeMillis() / 1000L);
    }

    @Test
    public void tokenFitsCookieSize() {
        String token = RememberMeCodec.encode(999999L, 1893456000L, PASSWORD_HASH, SECRET);
        assertTrue(token.length() < 128);
    }
}
