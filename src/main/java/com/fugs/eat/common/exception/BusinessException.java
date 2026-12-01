package com.fugs.eat.common.exception;

import com.fugs.eat.common.result.ResultCode;

/**
 * 可预期的业务异常：由全局异常处理器转成 Result 或错误页。
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;

    public BusinessException(String message) {
        this(ResultCode.PARAM_ERROR.getCode(), message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(ResultCode resultCode) {
        this(resultCode.getCode(), resultCode.getMsg());
    }

    public int getCode() {
        return code;
    }
}
