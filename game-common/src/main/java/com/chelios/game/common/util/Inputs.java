package com.chelios.game.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.regex.Pattern;

/**
 * 通用输入校验与脱敏工具，约束用户名、密码、角色名等外部输入。
 */
public final class Inputs {

    private static final Pattern ROLE_NAME = Pattern.compile("^[\\p{IsHan}A-Za-z0-9_]{2,12}$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,32}$");

    private Inputs() {
    }

    public static String requireRoleName(String raw) {
        String name = raw == null ? "" : raw.trim();
        if (!ROLE_NAME.matcher(name).matches()) {
            throw com.chelios.game.common.api.BizException.of(
                    com.chelios.game.common.api.ErrorCode.PARAM_INVALID,
                    "角色名需为 2-12 位汉字、字母、数字或下划线");
        }
        return name;
    }

    public static String requireUsername(String raw) {
        String username = raw == null ? "" : raw.trim().toLowerCase();
        if (!USERNAME.matcher(username).matches()) {
            throw com.chelios.game.common.api.BizException.of(
                    com.chelios.game.common.api.ErrorCode.PARAM_INVALID,
                    "用户名需为 4-32 位字母、数字或下划线");
        }
        return username;
    }

    public static String maskPhoneOrId(String value) {
        if (value == null || value.length() < 6) {
            return value;
        }
        return value.substring(0, 3) + "****" + value.substring(value.length() - 3);
    }

    /**
     * 用于日志的短摘要，避免打印完整敏感串。
     */
    public static String shortDigest(String value) {
        if (value == null) {
            return "";
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest).substring(0, 8);
        } catch (Exception e) {
            return "n/a";
        }
    }
}
