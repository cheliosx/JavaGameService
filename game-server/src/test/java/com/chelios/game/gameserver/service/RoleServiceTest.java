package com.chelios.game.gameserver.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.config.GamePushProperties;
import com.chelios.game.common.entity.GameServer;
import com.chelios.game.common.entity.PlayerRole;
import com.chelios.game.common.mapper.GameServerMapper;
import com.chelios.game.common.mapper.PlayerRoleMapper;
import com.chelios.game.common.push.PushTokenStore;
import com.chelios.game.common.service.MailService;
import com.chelios.game.gameserver.config.GameRoleProperties;
import com.chelios.game.gameserver.dto.CreateRoleRequest;
import com.chelios.game.gameserver.dto.RoleLoginResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 角色领域服务单元测试，覆盖建号、一账号一区服一角色、重名、列表缓存与角色登录。
 */
@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

    @Mock
    private PlayerRoleMapper playerRoleMapper;

    @Mock
    private GameServerMapper gameServerMapper;

    @Mock
    private RoleCache roleCache;

    @Mock
    private MailService mailService;

    @Mock
    private PushTokenStore pushTokenStore;

    private RoleService roleService;

    private GameServer server;

    @BeforeEach
    void setUp() {
        GameRoleProperties roleProperties = new GameRoleProperties();
        roleProperties.setInitialGold(500);
        GamePushProperties pushProperties = new GamePushProperties();
        pushProperties.setWsUrl("ws://127.0.0.1:8083/ws");
        pushProperties.setTokenTtl(Duration.ofHours(12));
        roleService = new RoleService(playerRoleMapper, gameServerMapper, roleCache,
                mailService, pushTokenStore, pushProperties, roleProperties);

        server = new GameServer();
        server.setId(1L);
        server.setName("一区");
        server.setStatus(1);
    }

    @Test
    void createShouldPersistRoleAndSendWelcomeMail() {
        when(gameServerMapper.selectById(1L)).thenReturn(server);
        when(playerRoleMapper.selectCount(any())).thenReturn(0L);

        var role = roleService.create(7L, new CreateRoleRequest(1L, "测试角色", ""));

        assertEquals("测试角色", role.name());
        assertEquals("一区", role.serverName());
        assertEquals(1, role.level());
        assertEquals(500L, role.gold());
        verify(playerRoleMapper).insert(any(PlayerRole.class));
        verify(roleCache).evictAccount(7L);
        verify(mailService).send(eq(7L), eq(1L), eq("新手礼包"), anyString(), eq("REWARD"));
    }

    @Test
    void createShouldRejectWhenAccountAlreadyHasRoleOnServer() {
        when(gameServerMapper.selectById(1L)).thenReturn(server);
        when(playerRoleMapper.selectCount(any())).thenReturn(1L);

        BizException error = assertThrows(BizException.class,
                () -> roleService.create(7L, new CreateRoleRequest(1L, "测试角色", "")));
        assertEquals(ErrorCode.ROLE_ALREADY_EXISTS, error.getErrorCode());
    }

    @Test
    void duplicateRoleNameShouldBeRejected() {
        when(gameServerMapper.selectById(1L)).thenReturn(server);
        when(playerRoleMapper.selectCount(any())).thenReturn(0L);
        when(playerRoleMapper.insert(any())).thenThrow(new DuplicateKeyException("dup"));

        BizException error = assertThrows(BizException.class,
                () -> roleService.create(7L, new CreateRoleRequest(1L, "测试角色", "")));
        assertEquals(ErrorCode.ROLE_NAME_EXISTS, error.getErrorCode());
    }

    @Test
    void concurrentDuplicateShouldReportRoleAlreadyExists() {
        when(gameServerMapper.selectById(1L)).thenReturn(server);
        when(playerRoleMapper.selectCount(any())).thenReturn(0L, 1L);
        when(playerRoleMapper.insert(any())).thenThrow(new DuplicateKeyException("uk_account_server"));

        BizException error = assertThrows(BizException.class,
                () -> roleService.create(7L, new CreateRoleRequest(1L, "测试角色", "")));
        assertEquals(ErrorCode.ROLE_ALREADY_EXISTS, error.getErrorCode());
    }

    @Test
    void disabledRoleShouldNotLogin() {
        PlayerRole role = role(2L, 7L, 1L, 0);
        when(roleCache.get(2L)).thenReturn(role);

        BizException error = assertThrows(BizException.class, () -> roleService.login(7L, 2L));
        assertEquals(ErrorCode.ACCOUNT_DISABLED, error.getErrorCode());
    }

    @Test
    void loginShouldIssuePushTokenAndReturnUnreadCount() {
        PlayerRole role = role(2L, 7L, 1L, 1);
        when(roleCache.get(2L)).thenReturn(role);
        when(gameServerMapper.selectById(1L)).thenReturn(server);
        when(pushTokenStore.issue(7L, 2L, 1L, "角色")).thenReturn("push-token");
        when(mailService.unreadCount(7L)).thenReturn(3L);

        RoleLoginResponse response = roleService.login(7L, 2L);

        assertEquals("push-token", response.pushToken());
        assertTrue(response.pushUrl().endsWith("token=push-token"));
        assertEquals(3L, response.unreadMailCount());
        assertEquals("一区", response.role().serverName());
    }

    @Test
    void listShouldUseCacheAndResolveServerNames() {
        PlayerRole role = role(2L, 7L, 1L, 1);
        when(roleCache.getList(7L, 1L)).thenReturn(List.of(role));
        when(gameServerMapper.selectBatchIds(any())).thenReturn(List.of(server));

        var result = roleService.list(7L, 1L);

        assertEquals(1, result.size());
        assertEquals("一区", result.get(0).serverName());
    }

    private PlayerRole role(long id, long accountId, long serverId, int status) {
        PlayerRole role = new PlayerRole();
        role.setId(id);
        role.setAccountId(accountId);
        role.setServerId(serverId);
        role.setName("角色");
        role.setStatus(status);
        role.setLevel(1);
        role.setExp(0L);
        role.setGold(1000L);
        role.setDiamond(0L);
        return role;
    }
}
