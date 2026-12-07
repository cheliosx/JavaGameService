package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chelios.game.admin.dto.GameServerRequest;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.entity.GameServer;
import com.chelios.game.common.entity.PlayerRole;
import com.chelios.game.common.mapper.GameServerMapper;
import com.chelios.game.common.mapper.PlayerRoleMapper;
import com.chelios.game.common.util.ChannelScopes;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameServerAdminService {

    private final GameServerMapper gameServerMapper;
    private final PlayerRoleMapper playerRoleMapper;

    public PageResult<GameServer> page(int pageNo, int pageSize, String keyword, Integer status) {
        LambdaQueryWrapper<GameServer> query = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            query.like(GameServer::getName, keyword.trim());
        }
        if (status != null) {
            query.eq(GameServer::getStatus, status);
        }
        query.orderByAsc(GameServer::getSortOrder).orderByAsc(GameServer::getId);
        Page<GameServer> page = gameServerMapper.selectPage(
                new Page<>(Math.max(1, pageNo), Math.min(Math.max(1, pageSize), 100)), query);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }

    public List<GameServer> listAll() {
        return gameServerMapper.selectList(new LambdaQueryWrapper<GameServer>()
                .orderByAsc(GameServer::getSortOrder)
                .orderByAsc(GameServer::getId));
    }

    @Transactional
    public GameServer create(GameServerRequest request) {
        GameServer server = new GameServer();
        apply(server, request);
        gameServerMapper.insert(server);
        return server;
    }

    @Transactional
    public void update(long id, GameServerRequest request) {
        GameServer existing = gameServerMapper.selectById(id);
        if (existing == null) {
            throw new BizException(ErrorCode.SERVER_NOT_FOUND);
        }
        GameServer patch = new GameServer();
        patch.setId(id);
        apply(patch, request);
        gameServerMapper.updateById(patch);
    }

    @Transactional
    public void delete(long id) {
        long roleCount = playerRoleMapper.selectCount(new LambdaQueryWrapper<PlayerRole>()
                .eq(PlayerRole::getServerId, id));
        if (roleCount > 0) {
            throw new BizException(ErrorCode.PARAM_INVALID, "该区服已有玩家角色，不能删除，请先下线");
        }
        gameServerMapper.deleteById(id);
    }

    private void apply(GameServer server, GameServerRequest request) {
        server.setName(request.name().trim());
        server.setHost(request.host().trim());
        server.setPort(request.port() == null ? 8082 : request.port());
        server.setChannelScope(ChannelScopes.normalize(request.channelScope()));
        server.setStatus(request.status() == null ? 1 : (request.status() == 1 ? 1 : 0));
        server.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
        server.setRecommended(Boolean.TRUE.equals(request.recommended()));
        server.setIcon(request.icon() == null ? "" : request.icon());
        server.setDescription(request.description() == null ? "" : request.description());
    }
}
