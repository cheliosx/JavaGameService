package com.chelios.game.common.security;

import com.chelios.game.common.push.PushMessage;
import com.chelios.game.common.push.PushScope;
import com.chelios.game.common.push.PushToken;
import com.chelios.game.common.push.PushType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 登录凭证与推送模型单元测试，覆盖过期边界、推送范围与消息类型。
 */
class TokenAndPushModelTest {

    @Test
    void accessTokenExpiryShouldBeInclusiveAtDeadline() {
        AccessToken token = new AccessToken("aid", 1, "password", "nick", "secret", 100, 200);
        assertFalse(token.expired(199));
        assertTrue(token.expired(200));
        assertTrue(token.expired(201));
    }

    @Test
    void pushTokenExpiryShouldBeInclusiveAtDeadline() {
        PushToken token = new PushToken("token", 1, 2, 3, "nick", 500);
        assertFalse(token.expired(499));
        assertTrue(token.expired(500));
    }

    @Test
    void globalPushShouldNotCarryUserTarget() {
        PushMessage message = PushMessage.global(PushType.ANNOUNCEMENT, 1L, 1L, "公告", "内容",
                Map.of("k", "v"));
        assertEquals(PushScope.GLOBAL, message.scope());
        assertNull(message.userId());
        assertEquals(1L, message.roleId());
        assertTrue(message.createdAt() > 0);
    }

    @Test
    void privatePushShouldTargetAccount() {
        PushMessage message = PushMessage.privateTo(9L, PushType.MAIL, 2L, 3L, "邮件", "内容", Map.of());
        assertEquals(PushScope.PRIVATE, message.scope());
        assertEquals(9L, message.userId());
        assertEquals(PushType.MAIL, message.type());
    }
}
