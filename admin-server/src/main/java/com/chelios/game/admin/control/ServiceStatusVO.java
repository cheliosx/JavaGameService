package com.chelios.game.admin.control;

/**
 * 后台服务健康状态视图。
 */
public record ServiceStatusVO(
        String name,
        String title,
        boolean healthy,
        boolean checked,
        long latencyMs,
        long checkedAt,
        int consecutiveFailures,
        String message) {
}
