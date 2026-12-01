package com.fugs.eat.auth;

import com.fugs.eat.service.impl.CaptchaServiceImpl;
import com.fugs.eat.vo.CaptchaVO;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * 验证码单测：不依赖 Spring，直接验证「一次性 + 大小写不敏感」。
 */
public class CaptchaServiceTest {

    private CaptchaServiceImpl captchaService;

    @Before
    public void setUp() throws Exception {
        captchaService = new CaptchaServiceImpl();
        Field ttl = CaptchaServiceImpl.class.getDeclaredField("ttlSeconds");
        ttl.setAccessible(true);
        ttl.setInt(captchaService, 180);
    }

    @Test
    public void generateReturnsFourCharCode() {
        CaptchaVO challenge = captchaService.generate();
        assertNotNull(challenge.getCaptchaId());
        assertFalse(challenge.getCaptchaId().isEmpty());
        assertEquals(4, challenge.getCode().length());
        assertEquals(180, challenge.getTtlSeconds());
    }

    @Test
    public void correctAnswerPassesOnceAndOnlyOnce() {
        CaptchaVO challenge = captchaService.generate();
        assertTrue(captchaService.verify(challenge.getCaptchaId(), challenge.getCode()));
        // 同一张图第二次提交必须失败
        assertFalse(captchaService.verify(challenge.getCaptchaId(), challenge.getCode()));
    }

    @Test
    public void answerIsCaseInsensitive() {
        CaptchaVO challenge = captchaService.generate();
        assertTrue(captchaService.verify(challenge.getCaptchaId(), challenge.getCode().toLowerCase()));
    }

    @Test
    public void wrongOrMissingInputIsRejected() {
        CaptchaVO challenge = captchaService.generate();
        assertFalse(captchaService.verify(challenge.getCaptchaId(), "zzzz"));
        assertFalse(captchaService.verify(challenge.getCaptchaId(), ""));
        assertFalse(captchaService.verify(null, "abcd"));
        assertFalse(captchaService.verify("not-exists", "abcd"));
    }
}
