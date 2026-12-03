package com.fugs.eat.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 读取 @RequireRole，方法级优先，其次类级。
 */
@Component
public class RoleInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 方法级 @RequireRole 优先于类级；都没标注则直接放行。
     * 未登录时放行，交给 LoginInterceptor 统一给出 401/302，避免这里重复写响应。
     * 角色不匹配时：API 返回 403 JSON，页面请求返回 403 错误页。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod method = (HandlerMethod) handler;
        RequireRole required = method.getMethodAnnotation(RequireRole.class);
        if (required == null) {
            required = AnnotatedElementUtils.findMergedAnnotation(method.getBeanType(), RequireRole.class);
        }
        if (required == null || required.value().length == 0) {
            return true;
        }

        HttpSession session = request.getSession(false);
        LoginUserVO user = session == null
                ? null
                : (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            // 登录拦截器会先处理；这里放行避免重复响应
            return true;
        }

        for (RoleEnum allowed : required.value()) {
            if (allowed.name().equals(user.getRole())) {
                return true;
            }
        }

        if (isApi(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            objectMapper.writeValue(response.getWriter(), Result.fail(ResultCode.FORBIDDEN));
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
