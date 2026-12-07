package com.chelios.game.common.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * HTTP 请求辅助工具，提供客户端 IP 解析等通用能力。
 */
public final class RequestUtils {

    private RequestUtils() {
    }

    /**
     * 获取真实客户端 IP，兼容 Nginx / 网关转发。
     */
    public static String clientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String[] headers = {"X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP", "WL-Proxy-Client-IP"};
        for (String header : headers) {
            String value = request.getHeader(header);
            if (value != null && !value.isBlank() && !"unknown".equalsIgnoreCase(value)) {
                int comma = value.indexOf(',');
                return (comma > 0 ? value.substring(0, comma) : value).trim();
            }
        }
        return request.getRemoteAddr();
    }

    public static String userAgent(HttpServletRequest request) {
        String ua = request == null ? null : request.getHeader("User-Agent");
        if (ua == null) {
            return "";
        }
        return ua.length() > 255 ? ua.substring(0, 255) : ua;
    }
}
