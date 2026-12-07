package com.chelios.game.common.api;

/**
 * 统一响应体。所有服务对外都返回该结构，HTTP 状态码固定 200，业务结果由 code 表达。
 */
public record ApiResult<T>(int code, String message, T data, long timestamp) {

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(ErrorCode.SUCCESS.getCode(), "ok", data, System.currentTimeMillis());
    }

    public static ApiResult<Void> ok() {
        return ok(null);
    }

    public static <T> ApiResult<T> fail(ErrorCode errorCode) {
        return fail(errorCode, errorCode.getMessage());
    }

    public static <T> ApiResult<T> fail(ErrorCode errorCode, String message) {
        return new ApiResult<>(errorCode.getCode(), message, null, System.currentTimeMillis());
    }

    public static <T> ApiResult<T> fail(int code, String message) {
        return new ApiResult<>(code, message, null, System.currentTimeMillis());
    }
}
