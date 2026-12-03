package com.fugs.eat.interceptor;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.service.RememberMeService;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 七天免登录恢复：对公开页面也生效，保证带 Cookie 访问首页时导航栏直接是登录态。
 * <p>
 * 只做「有合法 Cookie 就恢复 Session」，从不拦截请求；未登录仍由 LoginInterceptor 处理。
 */
@Component
public class RememberMeInterceptor implements HandlerInterceptor {

    @Autowired
    private RememberMeService rememberMeService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SessionKey.LOGIN_USER) != null) {
            return true;
        }

        LoginUserVO user = rememberMeService.resolve(request, response);
        if (user != null) {
            // 先确保会话存在，再轮换会话 ID，防止会话固定
            HttpSession newSession = request.getSession(true);
            request.changeSessionId();
            newSession.setAttribute(SessionKey.LOGIN_USER, user);
        }
        return true;
    }
}
