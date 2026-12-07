package com.chelios.game.gameserver.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.PlayerRole;
import com.chelios.game.common.push.PushPublisher;
import com.chelios.game.common.push.PushType;
import com.chelios.game.gameserver.config.GameRoleProperties;
import com.chelios.game.gameserver.dto.PrivateChatRequest;
import com.chelios.game.gameserver.dto.WorldChatRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 游戏内聊天服务单元测试，覆盖世界频道冷却、角色状态校验与私聊目标投递。
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class PushServiceTest {

    @Mock
    private RoleService roleService;

    @Mock
    private PushPublisher pushPublisher;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private PushService pushService;

    @BeforeEach
    void setUp() {
        GameRoleProperties properties = new GameRoleProperties();
        properties.setWorldChatCooldown(Duration.ofSeconds(2));
        pushService = new PushService(roleService, pushPublisher, redisTemplate, properties);
    }

    @Test
    void worldChatShouldPublishWhenCooldownAcquired() {
        PlayerRole role = role(2L, 7L, 1L, 1);
        when(roleService.getOwnedRole(2L, 7L)).thenReturn(role);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(eq("chat:world:2"), eq("1"), eq(2000L), eq(TimeUnit.MILLISECONDS)))
                .thenReturn(true);

        pushService.worldChat(7L, new WorldChatRequest("  你好  ", 2L));

        verify(pushPublisher).publishGlobal(eq(PushType.WORLD_CHAT), eq(2L), eq(1L),
                eq("世界频道"), eq("你好"), anyMap());
    }

    @Test
    void worldChatShouldRejectWhenCooldownHit() {
        PlayerRole role = role(2L, 7L, 1L, 1);
        when(roleService.getOwnedRole(2L, 7L)).thenReturn(role);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), eq(TimeUnit.MILLISECONDS)))
                .thenReturn(false);

        BizException error = assertThrows(BizException.class,
                () -> pushService.worldChat(7L, new WorldChatRequest("你好", 2L)));
        assertEquals(ErrorCode.LOGIN_RATE_LIMITED, error.getErrorCode());
        verify(pushPublisher, never()).publishGlobal(eq(PushType.WORLD_CHAT), anyLong(),
                anyLong(), anyString(), anyString(), anyMap());
    }

    @Test
    void disabledRoleShouldNotChat() {
        when(roleService.getOwnedRole(2L, 7L)).thenReturn(role(2L, 7L, 1L, 0));

        BizException error = assertThrows(BizException.class,
                () -> pushService.worldChat(7L, new WorldChatRequest("你好", 2L)));
        assertEquals(ErrorCode.ACCOUNT_DISABLED, error.getErrorCode());
    }

    @Test
    void privateChatShouldTargetReceiverAccount() {
        PlayerRole from = role(2L, 7L, 1L, 1);
        PlayerRole target = role(3L, 8L, 1L, 1);
        target.setServerId(1L);
        when(roleService.getOwnedRole(2L, 7L)).thenReturn(from);
        when(roleService.getRole(3L)).thenReturn(target);

        pushService.privateChat(7L, new PrivateChatRequest(3L, " 你好 ", 2L));

        verify(pushPublisher).publishPrivate(eq(8L), eq(PushType.PRIVATE_CHAT), eq(3L), eq(1L),
                eq("私聊"), eq("你好"), anyMap());
    }

    @Test
    void privateChatShouldRejectUnavailableTarget() {
        when(roleService.getOwnedRole(2L, 7L)).thenReturn(role(2L, 7L, 1L, 1));
        when(roleService.getRole(3L)).thenReturn(role(3L, 8L, 1L, 0));

        BizException error = assertThrows(BizException.class,
                () -> pushService.privateChat(7L, new PrivateChatRequest(3L, "你好", 2L)));
        assertEquals(ErrorCode.ROLE_NOT_FOUND, error.getErrorCode());
    }

    private PlayerRole role(long id, long accountId, long serverId, int status) {
        PlayerRole role = new PlayerRole();
        role.setId(id);
        role.setAccountId(accountId);
        role.setServerId(serverId);
        role.setName("角色" + id);
        role.setStatus(status);
        return role;
    }
}
