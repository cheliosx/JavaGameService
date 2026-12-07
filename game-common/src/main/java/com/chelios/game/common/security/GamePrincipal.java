package com.chelios.game.common.security;

/**
 * 通过签名校验后的调用者身份。
 */
public record GamePrincipal(long accountId, String accessId, String channel, String nickname) {
}
