package com.chelios.game.admin.control;

/**
 * 后台服务监控/托管状态视图。
 */
public record ServiceStatusVO(
        String name,
        String title,
        boolean healthy,
        boolean checked,
        boolean managed,
        Long pid,
        long latencyMs,
        long checkedAt,
        int consecutiveFailures,
        String message) {
}
