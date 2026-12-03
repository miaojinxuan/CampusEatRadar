package com.fugs.eat.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 安全响应头。在 web.xml 中配置，对所有请求生效。
 */
public class SecurityHeaderFilter implements Filter {

    /**
     * 严格 CSP：脚本/样式仅同源，禁止被 iframe 嵌套、禁止改 base 与表单外提；
     * style 放开 unsafe-inline 是为兼容现有 JSP 内联样式，全部外置后可进一步收紧。
     */
    private static final String CSP =
            "default-src 'self'; " +
            "img-src 'self' data:; " +
            "script-src 'self'; " +
            "style-src 'self' 'unsafe-inline'; " +
            "frame-ancestors 'none'; " +
            "base-uri 'self'; " +
            "form-action 'self'";

    /**
     * 为所有响应注入安全头；HSTS 仅在 HTTPS 请求下发送，避免本地 HTTP 调试被浏览器强制升级。
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse resp = (HttpServletResponse) response;

        resp.setHeader("Content-Security-Policy", CSP);
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        resp.setHeader("Permissions-Policy", "geolocation=(), microphone=(), camera=()");

        if (request instanceof HttpServletRequest && ((HttpServletRequest) request).isSecure()) {
            resp.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        }

        chain.doFilter(request, response);
    }
}
