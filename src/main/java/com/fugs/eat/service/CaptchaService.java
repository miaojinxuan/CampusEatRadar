package com.fugs.eat.service;

import com.fugs.eat.vo.CaptchaVO;

/**
 * 图形验证码：答案存本机内存，不建表、不依赖 Session。
 * <p>
 * captchaId 通过 HttpOnly Cookie 往返，验证时取出即删，保证一次性。
 */
public interface CaptchaService {

    /** 验证码 id 的 Cookie 名。 */
    String COOKIE_NAME = "CPT";

    /** 生成验证码，返回 id、答案与有效期。 */
    CaptchaVO generate();

    /** 校验并立即消费；id 为空、答案为空、过期或不匹配都返回 false。 */
    boolean verify(String captchaId, String input);
}
