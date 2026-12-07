package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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

/**
 * 区服管理领域服务，负责区服 CRUD、渠道范围归一化与删除前角色校验。
 */
@Service
@RequiredArgsConstructor
public class GameServerAdminService {

    private final GameServerMapper gameServerMapper;
    private final PlayerRoleMapper playerRoleMapper;

    public PageResult<GameServer> page(int pageNo, int pageSize, String keyword, Integer status) {
        QueryWrapper<GameServer> query = new QueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            query.like("name", keyword.trim());
        }
        if (status != null) {
            query.eq("status", status);
        }
        query.orderByAsc("sort_order").orderByAsc("id");
        Page<GameServer> page = gameServerMapper.selectPage(
                new Page<>(Math.max(1, pageNo), Math.min(Math.max(1, pageSize), 100)), query);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }

    public List<GameServer> listAll() {
        return gameServerMapper.selectList(new QueryWrapper<GameServer>()
                .orderByAsc("sort_order")
                .orderByAsc("id"));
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
        long roleCount = playerRoleMapper.selectCount(new QueryWrapper<PlayerRole>()
                .eq("server_id", id));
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
