package com.chelios.game.gameserver.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.config.GamePushProperties;
import com.chelios.game.common.entity.GameServer;
import com.chelios.game.common.entity.PlayerRole;
import com.chelios.game.common.mapper.GameServerMapper;
import com.chelios.game.common.mapper.PlayerRoleMapper;
import com.chelios.game.common.push.PushTokenStore;
import com.chelios.game.common.service.MailService;
import com.chelios.game.common.util.Inputs;
import com.chelios.game.gameserver.config.GameRoleProperties;
import com.chelios.game.gameserver.dto.CreateRoleRequest;
import com.chelios.game.gameserver.dto.RoleLoginResponse;
import com.chelios.game.gameserver.dto.RoleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 角色领域服务：建号、列表、详情、进入游戏（签发推送令牌）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {

    private final PlayerRoleMapper playerRoleMapper;
    private final GameServerMapper gameServerMapper;
    private final RoleCache roleCache;
    private final MailService mailService;
    private final PushTokenStore pushTokenStore;
    private final GamePushProperties pushProperties;
    private final GameRoleProperties roleProperties;

    @Transactional
    public RoleVO create(long accountId, CreateRoleRequest request) {
        String name = Inputs.requireRoleName(request.name());
        GameServer server = requireOpenServer(request.serverId());

        long count = countRoles(accountId, server.getId());
        if (count > 0) {
            throw new BizException(ErrorCode.ROLE_ALREADY_EXISTS);
        }

        PlayerRole role = new PlayerRole();
        role.setAccountId(accountId);
        role.setServerId(server.getId());
        role.setName(name);
        role.setLevel(1);
        role.setExp(0L);
        role.setGold(roleProperties.getInitialGold());
        role.setDiamond(0L);
        role.setAvatar(request.avatar() == null ? "" : request.avatar());
        role.setStatus(1);
        try {
            playerRoleMapper.insert(role);
        } catch (DuplicateKeyException e) {
            // 唯一索引 uk_account_server 与 uk_server_name 都可能触发，需区分并返回准确错误。
            if (countRoles(accountId, server.getId()) > 0) {
                throw new BizException(ErrorCode.ROLE_ALREADY_EXISTS);
            }
            throw new BizException(ErrorCode.ROLE_NAME_EXISTS);
        }
        roleCache.evictAccount(accountId);

        mailService.send(accountId, server.getId(), "新手礼包",
                "欢迎来到 " + server.getName() + "！这是你的新手礼包，祝游戏愉快。", "REWARD");
        return toVO(role, server.getName());
    }

    public List<RoleVO> list(long accountId, Long serverId) {
        List<PlayerRole> roles = roleCache.getList(accountId, serverId);
        if (roles == null) {
            QueryWrapper<PlayerRole> query = new QueryWrapper<PlayerRole>()
                    .eq("account_id", accountId)
                    .orderByAsc("id");
            if (serverId != null) {
                query.eq("server_id", serverId);
            }
            roles = playerRoleMapper.selectList(query);
            roleCache.putList(accountId, serverId, roles);
        }
        Map<Long, String> serverNames = serverNames(roles.stream().map(role -> role.getServerId()).toList());
        return roles.stream()
                .map(role -> toVO(role, serverNames.getOrDefault(role.getServerId(), "未知区服")))
                .toList();
    }

    public RoleVO detail(long roleId, long accountId) {
        PlayerRole role = getOwnedRole(roleId, accountId);
        GameServer server = gameServerMapper.selectById(role.getServerId());
        return toVO(role, server == null ? "未知区服" : server.getName());
    }

    public RoleLoginResponse login(long accountId, long roleId) {
        PlayerRole role = getOwnedRole(roleId, accountId);
        if (role.getStatus() != null && role.getStatus() != 1) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED, "角色已被禁用");
        }
        GameServer server = requireOpenServer(role.getServerId());

        LocalDateTime now = LocalDateTime.now();
        PlayerRole patch = new PlayerRole();
        patch.setId(role.getId());
        patch.setLastLoginAt(now);
        playerRoleMapper.updateById(patch);
        role.setLastLoginAt(now);
        roleCache.put(role);

        String pushToken = pushTokenStore.issue(accountId, role.getId(), role.getServerId(), role.getName());
        String pushUrl = appendToken(pushProperties.getWsUrl(), pushToken);
        long pushExpiresAt = System.currentTimeMillis() + pushProperties.getTokenTtl().toMillis();
        return new RoleLoginResponse(toVO(role, server.getName()), pushToken, pushUrl,
                pushExpiresAt, mailService.unreadCount(accountId));
    }

    public void logout(long accountId, String pushToken) {
        if (pushToken == null || pushToken.isBlank()) {
            return;
        }
        Optional<com.chelios.game.common.push.PushToken> token = pushTokenStore.get(pushToken);
        if (token.isPresent() && token.get().accountId() == accountId) {
            pushTokenStore.revoke(pushToken);
        }
    }

    public PlayerRole getOwnedRole(long roleId, long accountId) {
        PlayerRole role = getRole(roleId);
        if (!role.getAccountId().equals(accountId)) {
            throw new BizException(ErrorCode.ROLE_NOT_OWNED);
        }
        return role;
    }

    public PlayerRole getRole(long roleId) {
        PlayerRole cached = roleCache.get(roleId);
        if (cached != null) {
            return cached;
        }
        PlayerRole role = playerRoleMapper.selectById(roleId);
        if (role == null) {
            throw new BizException(ErrorCode.ROLE_NOT_FOUND);
        }
        roleCache.put(role);
        return role;
    }

    private long countRoles(long accountId, long serverId) {
        return playerRoleMapper.selectCount(new QueryWrapper<PlayerRole>()
                .eq("account_id", accountId)
                .eq("server_id", serverId));
    }

    private GameServer requireOpenServer(Long serverId) {
        GameServer server = gameServerMapper.selectById(serverId);
        if (server == null) {
            throw new BizException(ErrorCode.SERVER_NOT_FOUND);
        }
        if (server.getStatus() == null || server.getStatus() != 1) {
            throw new BizException(ErrorCode.SERVER_MAINTENANCE);
        }
        return server;
    }

    private Map<Long, String> serverNames(Collection<Long> serverIds) {
        if (serverIds.isEmpty()) {
            return Map.of();
        }
        return gameServerMapper.selectBatchIds(serverIds.stream().distinct().toList()).stream()
                .collect(Collectors.toMap(server -> server.getId(), server -> server.getName(),
                        (a, b) -> a, java.util.HashMap::new));
    }

    private RoleVO toVO(PlayerRole role, String serverName) {
        return new RoleVO(role.getId(), role.getAccountId(), role.getServerId(), serverName,
                role.getName(), role.getLevel(), role.getExp(), role.getGold(), role.getDiamond(),
                role.getAvatar(), role.getStatus(), role.getCreatedAt(), role.getLastLoginAt());
    }

    private String appendToken(String url, String token) {
        if (url == null || url.isBlank()) {
            return "";
        }
        return url + (url.contains("?") ? "&" : "?") + "token=" + token;
    }
}
