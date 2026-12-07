package com.chelios.game.login.service;

import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.mapper.GameServerMapper;
import com.chelios.game.login.dto.ServerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 登录服区服领域服务，按渠道范围过滤区服并输出客户端视图。
 */
@Service
@RequiredArgsConstructor
public class ServerListService {

    private final GameServerMapper gameServerMapper;

    public List<ServerVO> list(Channel channel) {
        return gameServerMapper.selectOpenForChannel(channel.getCode()).stream()
                .map(server -> new ServerVO(
                        server.getId(),
                        server.getName(),
                        server.getHost(),
                        server.getPort(),
                        server.getRecommended(),
                        server.getStatus(),
                        server.getIcon(),
                        server.getDescription()))
                .toList();
    }
}
