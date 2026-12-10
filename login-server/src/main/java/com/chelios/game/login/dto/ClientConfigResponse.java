package com.chelios.game.login.dto;

import java.util.Map;

/**
 * 客户端启动配置响应。
 */
public record ClientConfigResponse(String serverDomain, Map<String, Object> config) {
}
