package com.fugs.eat.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 取客户端 IP。只有确实在反向代理后面时才应信任 X-Forwarded-For。
 */
public final class IpUtil {

    private static final String UNKNOWN = "unknown";

    private IpUtil() {
    }

    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (isInvalid(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (isInvalid(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (isInvalid(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (isInvalid(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return isInvalid(ip) ? UNKNOWN : ip;
    }

    private static boolean isInvalid(String ip) {
        return ip == null || ip.trim().isEmpty() || UNKNOWN.equalsIgnoreCase(ip);
    }
}
