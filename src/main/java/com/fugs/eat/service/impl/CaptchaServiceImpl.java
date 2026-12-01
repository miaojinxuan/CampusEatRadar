package com.fugs.eat.service.impl;

import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.service.CaptchaService;
import com.fugs.eat.vo.CaptchaVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 验证码实现：{@code LocalCache} 存 captchaId -> 答案，TTL 默认 3 分钟。
 * <p>
 * 单机内存即可；多实例部署时把 LocalCache 换成 Redis 即可，接口不变。
 * 答案不写日志、不返回前端，取出即删。
 */
@Service
public class CaptchaServiceImpl implements CaptchaService {

    private static final char[] CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();
    private static final int CODE_LENGTH = 4;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final LocalCache<String, String> cache = new LocalCache<>();
    /** captchaId 随机、基数不可控，定期清理过期键避免内存持续增长。 */
    private final AtomicInteger generateCount = new AtomicInteger();

    @Value("${auth.captcha.ttl-seconds:180}")
    private int ttlSeconds;

    @Override
    public CaptchaVO generate() {
        if ((generateCount.incrementAndGet() & 63) == 0) {
            cache.purgeExpired();
        }
        String captchaId = UUID.randomUUID().toString().replace("-", "");
        String code = randomCode(CODE_LENGTH);
        cache.put(key(captchaId), code.toLowerCase(Locale.ROOT), ttlSeconds * 1000L);

        CaptchaVO vo = new CaptchaVO();
        vo.setCaptchaId(captchaId);
        vo.setCode(code);
        vo.setTtlSeconds(ttlSeconds);
        return vo;
    }

    @Override
    public boolean verify(String captchaId, String input) {
        if (captchaId == null || captchaId.trim().isEmpty()
                || input == null || input.trim().isEmpty()) {
            return false;
        }
        String cacheKey = key(captchaId.trim());
        String expected = cache.get(cacheKey);
        // 无论对错都删除，保证一图一用
        cache.remove(cacheKey);
        return expected != null && expected.equalsIgnoreCase(input.trim());
    }

    private String key(String captchaId) {
        return "captcha:" + captchaId;
    }

    private String randomCode(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(CHARS[RANDOM.nextInt(CHARS.length)]);
        }
        return builder.toString();
    }
}
