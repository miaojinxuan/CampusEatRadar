package com.fugs.eat.common.exception;

import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 全局异常：
 * - /api/** 返回 JSON
 * - 页面请求返回 error/500.jsp，不把堆栈吐给浏览器
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 业务异常：按 ResultCode 映射 HTTP 状态（401/403/404/429/500），其余落到 400；
     * 页面请求渲染 error/500，只带 message，不回显堆栈。
     */
    @ExceptionHandler(BusinessException.class)
    public Object handleBusiness(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常: {}", e.getMessage());
        if (isApi(request)) {
            return ResponseEntity.status(toHttpStatus(e.getCode()))
                    .body(Result.fail(e.getCode(), e.getMessage()));
        }
        ModelAndView mv = new ModelAndView("error/500");
        mv.addObject("message", e.getMessage());
        return mv;
    }

    /** 容器层上传超限（早于业务校验触发），统一转成参数错误提示。 */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Object handleUploadSize(MaxUploadSizeExceededException e, HttpServletRequest request) {
        String msg = "图片不能超过 5MB";
        log.warn("上传超限: {}", e.getMessage());
        if (isApi(request)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Result.fail(ResultCode.PARAM_ERROR.getCode(), msg));
        }
        ModelAndView mv = new ModelAndView("error/500");
        mv.addObject("message", msg);
        return mv;
    }

    /** 兜底：未知异常打 error 日志，前端只拿到通用文案，避免堆栈/内部信息泄露。 */
    @ExceptionHandler(Exception.class)
    public Object handleException(Exception e, HttpServletRequest request) {
        log.error("未处理异常", e);
        if (isApi(request)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.fail(ResultCode.SYSTEM_ERROR));
        }
        ModelAndView mv = new ModelAndView("error/500");
        mv.addObject("message", ResultCode.SYSTEM_ERROR.getMsg());
        return mv;
    }

    private boolean isApi(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath))
                ? uri.substring(contextPath.length())
                : uri;
        return path.startsWith("/api/");
    }

    /** 业务码 → HTTP 状态，便于前端按状态码统一处理；未列出的一律 400。 */
    private HttpStatus toHttpStatus(int code) {
        if (code == ResultCode.UNAUTHORIZED.getCode()) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (code == ResultCode.FORBIDDEN.getCode()) {
            return HttpStatus.FORBIDDEN;
        }
        if (code == ResultCode.NOT_FOUND.getCode()) {
            return HttpStatus.NOT_FOUND;
        }
        if (code == ResultCode.TOO_MANY_REQUESTS.getCode()) {
            return HttpStatus.TOO_MANY_REQUESTS;
        }
        if (code == ResultCode.SYSTEM_ERROR.getCode()) {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return HttpStatus.BAD_REQUEST;
    }
}
