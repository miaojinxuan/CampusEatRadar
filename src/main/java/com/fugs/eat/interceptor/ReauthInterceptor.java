package com.fugs.eat.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 二次认证拦截：高危接口在 5 分钟内重新输入过密码才放行。
 * 目前只实现，M8 再把它挂到导出/批量禁用等路径上。
 */
@Component
public class ReauthInterceptor implements HandlerInterceptor {

    private static final long WINDOW_MILLIS = 5 * 60 * 1000L;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        Long reauthAt = session == null ? null : (Long) session.getAttribute(SessionKey.REAUTH_AT);

        if (reauthAt != null && System.currentTimeMillis() - reauthAt <= WINDOW_MILLIS) {
            return true;
        }

        if (isApi(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            objectMapper.writeValue(response.getWriter(),
                    Result.fail(ResultCode.FORBIDDEN.getCode(), "请先完成二次验证"));
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
        return false;
    }

    private boolean isApi(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return path.startsWith("/api/");
    }
}
