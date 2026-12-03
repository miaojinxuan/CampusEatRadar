package com.fugs.eat.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cookie 读写工具。
 * <p>
 * Servlet 4 的 {@link Cookie} 不支持 SameSite，这里手工拼 Set-Cookie，
 * 统一加上 HttpOnly + SameSite=Lax，HTTPS 场景按配置追加 Secure。
 * 只用于短小的无敏感明文（验证码 id、签名令牌），不存放密码。
 */
public final class CookieUtil {

    private CookieUtil() {
    }

    public static String read(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    /**
     * 写入 Cookie。
     *
     * @param maxAgeSeconds 0 表示立即删除
     * @param path          作用路径，通常传 request.getContextPath()
     */
    public static void write(HttpServletResponse response, String name, String value,
                             int maxAgeSeconds, String path, boolean secure) {
        StringBuilder header = new StringBuilder();
        header.append(name).append('=').append(value == null ? "" : value);
        header.append("; Path=").append(normalizePath(path));
        header.append("; Max-Age=").append(Math.max(maxAgeSeconds, 0));
        header.append("; HttpOnly; SameSite=Lax");
        if (secure) {
            header.append("; Secure");
        }
        response.addHeader("Set-Cookie", header.toString());
    }

    public static void clear(HttpServletResponse response, String name, String path, boolean secure) {
        write(response, name, "", 0, path, secure);
    }

    private static String normalizePath(String path) {
        return path == null || path.trim().isEmpty() ? "/" : path.trim();
    }
}
