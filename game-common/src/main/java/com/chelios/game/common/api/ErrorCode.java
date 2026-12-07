package com.chelios.game.common.api;

import lombok.Getter;

/**
 * 业务错误码。号段规则：4xxxx 客户端错误，5xxxx 服务端错误。
 */
@Getter
public enum ErrorCode {

    SUCCESS(0, "ok"),

    PARAM_INVALID(40000, "参数不合法"),
    CHANNEL_NOT_SUPPORTED(40001, "不支持的登录渠道"),
    THIRD_PARTY_LOGIN_FAILED(40002, "第三方登录失败"),
    PASSWORD_INVALID(40003, "账号或密码错误"),
    USERNAME_EXISTS(40004, "用户名已存在"),
    ROLE_NAME_EXISTS(40005, "角色名已存在"),
    ROLE_LIMIT_EXCEEDED(40006, "该区服角色数量已达上限"),
    MAIL_NOT_FOUND(40007, "邮件不存在"),

    UNAUTHORIZED(40100, "未授权"),
    TOKEN_EXPIRED(40101, "登录状态已过期，请重新登录"),
    SIGN_INVALID(40102, "签名校验失败"),
    SIGN_EXPIRED(40103, "请求已过期，请校准客户端时间"),
    SIGN_REPLAYED(40104, "重复的请求，请更换随机串"),
    ADMIN_TOKEN_INVALID(40105, "管理员登录状态无效"),

    ACCOUNT_BANNED(40300, "账号已被封禁"),
    ACCOUNT_DISABLED(40301, "账号不可用"),
    PERMISSION_DENIED(40302, "没有操作权限"),
    SERVER_MAINTENANCE(40303, "区服维护中"),
    ROLE_NOT_OWNED(40304, "角色不属于当前账号"),

    NOT_FOUND(40400, "资源不存在"),
    ROLE_NOT_FOUND(40401, "角色不存在"),
    SERVER_NOT_FOUND(40402, "区服不存在"),
    ADMIN_USER_NOT_FOUND(40403, "管理员不存在"),

    LOGIN_RATE_LIMITED(42900, "尝试次数过多，请稍后再试"),

    SYSTEM_ERROR(50000, "系统繁忙，请稍后再试"),
    DB_ERROR(50001, "数据存储异常"),
    REDIS_ERROR(50002, "缓存服务异常"),
    PUSH_ERROR(50003, "消息推送失败");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
