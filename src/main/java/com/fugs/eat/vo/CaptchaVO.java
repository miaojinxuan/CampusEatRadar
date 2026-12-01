package com.fugs.eat.vo;

import java.io.Serializable;

/**
 * 验证码挑战：captchaId 写入 HttpOnly Cookie，code 只用于服务端绘制图片。
 * 不返回给前端 JSON，避免答案泄露。
 */
public class CaptchaVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String captchaId;
    private String code;
    private int ttlSeconds;

    public String getCaptchaId() {
        return captchaId;
    }

    public void setCaptchaId(String captchaId) {
        this.captchaId = captchaId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getTtlSeconds() {
        return ttlSeconds;
    }

    public void setTtlSeconds(int ttlSeconds) {
        this.ttlSeconds = ttlSeconds;
    }
}
