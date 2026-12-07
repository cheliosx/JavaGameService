package com.chelios.setup;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * 初始化令牌单元测试，验证缺失和错误令牌会被拒绝。
 */
class SetupTokenServiceTest {

    @Test
    void invalidAndMissingTokensShouldBeRejected() {
        SetupTokenService service = new SetupTokenService();
        assertFalse(service.verify(null));
        assertFalse(service.verify(""));
        assertFalse(service.verify("not-the-token"));
    }
}
