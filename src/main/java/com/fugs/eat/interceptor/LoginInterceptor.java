package com.fugs.eat.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.service.UserService;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.net.URLEncoder;

/**
 * 登录拦截：
 * - 页面请求 → 302 到 /login?redirect=...
 * - /api/** → 401 JSON
 * - 每次请求查一次 status，实现“禁用即踢”
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private UserService userService;

    /**
     * 每次请求都校验用户是否仍为启用状态：禁用后无需等会话过期即可踢下线，
     * 代价是每个受保护请求多一次状态查询；会话已被禁用时立即失效并返回未登录。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        LoginUserVO user = session == null
                ? null
                : (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);

        if (user == null) {
            return unauthorized(request, response);
        }

        if (!userService.isEnabled(user.getId())) {
            session.invalidate();
            return unauthorized(request, response);
        }
        return true;
    }

    /**
     * 未登录响应按调用端区分：/api/** 返回 401 JSON 便于前端统一拦截；
     * 页面请求 302 到登录页，并把原路径（含 query）编码进 redirect，登录后可回跳。
     */
    private boolean unauthorized(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        if (isApi(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            objectMapper.writeValue(response.getWriter(), Result.fail(ResultCode.UNAUTHORIZED));
            return false;
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        String query = request.getQueryString();
        String redirect = (query == null || query.isEmpty()) ? path : path + "?" + query;
        response.sendRedirect(request.getContextPath() + "/login?redirect="
                + URLEncoder.encode(redirect, "UTF-8"));
        return false;
    }

    private boolean isApi(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return path.startsWith("/api/");
    }
}
