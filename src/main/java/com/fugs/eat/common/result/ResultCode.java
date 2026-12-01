package com.fugs.eat.common.result;

/**
 * 业务错误码。0 成功，其余按 4xxxx / 5xxxx 分段。
 * 前端以 code 判断；GlobalExceptionHandler 会把 401/403/404/429/500 映射为对应 HTTP 状态。
 */
public enum ResultCode {

    SUCCESS(0, "成功"),
    PARAM_ERROR(40001, "参数错误"),
    UNAUTHORIZED(40101, "请先登录"),
    FORBIDDEN(40301, "无权操作"),
    NOT_FOUND(40401, "内容不存在"),
    TOO_MANY_REQUESTS(42901, "操作太频繁，请稍后再试"),
    SYSTEM_ERROR(50000, "系统开小差了，请稍后再试");

    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
