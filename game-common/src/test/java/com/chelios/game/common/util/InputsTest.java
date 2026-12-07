package com.chelios.game.common.util;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 通用输入校验与脱敏工具单元测试，覆盖用户名、角色名、手机号脱敏与日志摘要。
 */
class InputsTest {

    @Test
    void roleNameShouldAcceptChineseLettersDigitsAndUnderscore() {
        assertEquals("测试_01", Inputs.requireRoleName("  测试_01  "));
        assertEquals("abc123", Inputs.requireRoleName("abc123"));
    }

    @Test
    void invalidRoleNameShouldThrowParamInvalid() {
        BizException tooShort = assertThrows(BizException.class, () -> Inputs.requireRoleName("a"));
        assertEquals(ErrorCode.PARAM_INVALID, tooShort.getErrorCode());
        assertThrows(BizException.class, () -> Inputs.requireRoleName("a".repeat(13)));
        assertThrows(BizException.class, () -> Inputs.requireRoleName("测试 玩家"));
        assertThrows(BizException.class, () -> Inputs.requireRoleName(null));
    }

    @Test
    void usernameShouldBeTrimmedAndLowercase() {
        assertEquals("player_01", Inputs.requireUsername("  PLAYER_01 "));
    }

    @Test
    void invalidUsernameShouldThrowParamInvalid() {
        assertThrows(BizException.class, () -> Inputs.requireUsername("abc"));
        assertThrows(BizException.class, () -> Inputs.requireUsername("玩家_01"));
        assertThrows(BizException.class, () -> Inputs.requireUsername("bad-name"));
    }

    @Test
    void maskPhoneOrIdShouldKeepPrefixAndSuffix() {
        assertEquals("138****000", Inputs.maskPhoneOrId("13800138000"));
        assertEquals("12345", Inputs.maskPhoneOrId("12345"));
        assertNull(Inputs.maskPhoneOrId(null));
    }

    @Test
    void shortDigestShouldBeStableAndSafe() {
        String first = Inputs.shortDigest("sensitive-value");
        assertEquals(first, Inputs.shortDigest("sensitive-value"));
        assertEquals(8, first.length());
        assertEquals("", Inputs.shortDigest(null));
        assertTrue(first.matches("[0-9a-f]{8}"));
    }
}
