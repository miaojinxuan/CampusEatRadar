package com.fugs.eat.common.enums;

/**
 * 评价审核状态。
 */
public enum AuditStatusEnum {

    PENDING(0, "审核中"),
    APPROVED(1, "已通过"),
    REJECTED(2, "未通过");

    private final int code;
    private final String desc;

    AuditStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static AuditStatusEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AuditStatusEnum status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
