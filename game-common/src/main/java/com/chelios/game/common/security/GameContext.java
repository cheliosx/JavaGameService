package com.chelios.game.common.security;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;

/**
 * 当前请求上下文。由签名过滤器写入，请求结束后必须清理（filter 的 finally 中调用 clear）。
 */
public final class GameContext {

    private static final ThreadLocal<GamePrincipal> HOLDER = new ThreadLocal<>();

    private GameContext() {
    }

    public static void set(GamePrincipal principal) {
        HOLDER.set(principal);
    }

    public static GamePrincipal get() {
        return HOLDER.get();
    }

    public static GamePrincipal require() {
        GamePrincipal principal = HOLDER.get();
        if (principal == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return principal;
    }

    public static long accountId() {
        return require().accountId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
