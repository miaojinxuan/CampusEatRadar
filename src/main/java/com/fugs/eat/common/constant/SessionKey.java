package com.fugs.eat.common.constant;

/**
 * Session key 统一收口，避免各处手写字符串。
 */
public final class SessionKey {

    public static final String LOGIN_USER = "loginUser";
    public static final String CAPTCHA_CODE = "captchaCode";
    public static final String CSRF_TOKEN = "csrfToken";
    public static final String REAUTH_AT = "reauthAt";

    private SessionKey() {
    }
}
