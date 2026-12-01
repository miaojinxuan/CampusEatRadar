package com.fugs.eat.vo;

import java.io.Serializable;

/**
 * 管理员邀请码展示对象。
 * <p>
 * 只用于生成页与一次性的前端展示，不写入 Session、不落库。
 * 时间用字符串承载，避免 LocalDateTime 的 JSON 序列化问题。
 */
public class InviteCodeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String code;
    private Long issuerId;
    private String batch;
    private int ttlHours;
    private long expireAtSeconds;
    private String expireAtText;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Long getIssuerId() {
        return issuerId;
    }

    public void setIssuerId(Long issuerId) {
        this.issuerId = issuerId;
    }

    public String getBatch() {
        return batch;
    }

    public void setBatch(String batch) {
        this.batch = batch;
    }

    public int getTtlHours() {
        return ttlHours;
    }

    public void setTtlHours(int ttlHours) {
        this.ttlHours = ttlHours;
    }

    public long getExpireAtSeconds() {
        return expireAtSeconds;
    }

    public void setExpireAtSeconds(long expireAtSeconds) {
        this.expireAtSeconds = expireAtSeconds;
    }

    public String getExpireAtText() {
        return expireAtText;
    }

    public void setExpireAtText(String expireAtText) {
        this.expireAtText = expireAtText;
    }
}
