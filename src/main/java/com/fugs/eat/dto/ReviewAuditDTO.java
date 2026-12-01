package com.fugs.eat.dto;

/**
 * 审核入参：target 1 通过 / 2 驳回，驳回必须填理由。
 */
public class ReviewAuditDTO {

    private Integer target;
    private String reason;

    public Integer getTarget() {
        return target;
    }

    public void setTarget(Integer target) {
        this.target = target;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
