package com.chelios.game.admin.service;

import com.chelios.game.admin.dto.GameServerRequest;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.GameServer;
import com.chelios.game.common.mapper.GameServerMapper;
import com.chelios.game.common.mapper.PlayerRoleMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 区服管理服务单元测试，覆盖渠道范围归一化、状态映射与删除前角色校验。
 */
@ExtendWith(MockitoExtension.class)
class GameServerAdminServiceTest {

    @Mock
    private GameServerMapper gameServerMapper;

    @Mock
    private PlayerRoleMapper playerRoleMapper;

    @InjectMocks
    private GameServerAdminService gameServerAdminService;

    @Test
    void createShouldNormalizeChannelScopeAndStatus() {
        GameServerRequest request = new GameServerRequest("一区", "127.0.0.1", 8082,
                "wechat,douyin", 2, 10, true, "", "");

        gameServerAdminService.create(request);

        ArgumentCaptor<GameServer> captor = ArgumentCaptor.forClass(GameServer.class);
        verify(gameServerMapper).insert(captor.capture());
        GameServer saved = captor.getValue();
        assertEquals("wechat_mini,douyin_mini", saved.getChannelScope());
        assertEquals(0, saved.getStatus());
        assertTrue(saved.getRecommended());
        assertEquals(10, saved.getSortOrder());
    }

    @Test
    void deleteShouldRejectServerWithRoles() {
        when(playerRoleMapper.selectCount(any())).thenReturn(1L);

        BizException error = assertThrows(BizException.class, () -> gameServerAdminService.delete(1L));

        assertEquals(ErrorCode.PARAM_INVALID, error.getErrorCode());
        verify(gameServerMapper, never()).deleteById(anyLong());
    }

    @Test
    void deleteShouldRemoveEmptyServer() {
        when(playerRoleMapper.selectCount(any())).thenReturn(0L);

        gameServerAdminService.delete(1L);

        verify(gameServerMapper).deleteById(1L);
    }
}
