package com.chelios.game.login.service;

import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.entity.GameServer;
import com.chelios.game.common.mapper.GameServerMapper;
import com.chelios.game.login.dto.ServerVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 登录服区服列表单元测试，覆盖渠道透传、视图映射与空列表。
 */
@ExtendWith(MockitoExtension.class)
class ServerListServiceTest {

    @Mock
    private GameServerMapper gameServerMapper;

    @InjectMocks
    private ServerListService serverListService;

    @Test
    void shouldMapServerEntityToView() {
        GameServer server = new GameServer();
        server.setId(1L);
        server.setName("一区");
        server.setHost("127.0.0.1");
        server.setPort(8082);
        server.setRecommended(true);
        server.setStatus(1);
        server.setIcon("icon");
        server.setDescription("描述");
        when(gameServerMapper.selectOpenForChannel(Channel.WECHAT_MINI.getCode()))
                .thenReturn(List.of(server));

        List<ServerVO> result = serverListService.list(Channel.WECHAT_MINI);

        assertEquals(1, result.size());
        assertEquals("一区", result.get(0).name());
        assertEquals(8082, result.get(0).port());
        assertTrue(result.get(0).recommended());
        verify(gameServerMapper).selectOpenForChannel("wechat_mini");
    }

    @Test
    void emptyServersShouldReturnEmptyList() {
        when(gameServerMapper.selectOpenForChannel(Channel.PASSWORD.getCode())).thenReturn(List.of());
        assertTrue(serverListService.list(Channel.PASSWORD).isEmpty());
    }
}
