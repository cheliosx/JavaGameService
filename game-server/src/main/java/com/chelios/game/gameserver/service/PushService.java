package com.chelios.game.gameserver.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.PlayerRole;
import com.chelios.game.common.push.PushPublisher;
import com.chelios.game.common.push.PushType;
import com.chelios.game.common.redis.RedisKeys;
import com.chelios.game.gameserver.config.GameRoleProperties;
import com.chelios.game.gameserver.dto.PrivateChatRequest;
import com.chelios.game.gameserver.dto.WorldChatRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 游戏内消息 → Redis Stream。推送服负责实际投递：
 * 世界频道全服广播；私聊仅在对方在线时下发，离线则由推送服暂存、上线补发。
 */
@Service
@RequiredArgsConstructor
public class PushService {

    private final RoleService roleService;
    private final PushPublisher pushPublisher;
    private final StringRedisTemplate redisTemplate;
    private final GameRoleProperties roleProperties;

    public void worldChat(long accountId, WorldChatRequest request) {
        PlayerRole role = roleService.getOwnedRole(request.roleId(), accountId);
        if (role.getStatus() == null || role.getStatus() != 1) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED, "角色已被禁用");
        }
        String cooldownKey = RedisKeys.CHAT_WORLD_PREFIX + role.getId();
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(cooldownKey, "1", roleProperties.getWorldChatCooldown().toMillis(),
                        TimeUnit.MILLISECONDS);
        if (!Boolean.TRUE.equals(acquired)) {
            throw new BizException(ErrorCode.LOGIN_RATE_LIMITED, "发言太频繁，请稍后再试");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("roleId", role.getId());
        data.put("roleName", role.getName());
        data.put("serverId", role.getServerId());
        data.put("content", request.content().trim());
        pushPublisher.publishGlobal(PushType.WORLD_CHAT, role.getId(), role.getServerId(),
                "世界频道", request.content().trim(), data);
    }

    public void privateChat(long accountId, PrivateChatRequest request) {
        PlayerRole from = roleService.getOwnedRole(request.fromRoleId(), accountId);
        PlayerRole target = roleService.getRole(request.targetRoleId());
        if (target.getStatus() == null || target.getStatus() != 1) {
            throw new BizException(ErrorCode.ROLE_NOT_FOUND, "对方角色不可用");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("fromRoleId", from.getId());
        data.put("fromName", from.getName());
        data.put("toRoleId", target.getId());
        data.put("serverId", target.getServerId());
        data.put("content", request.content().trim());
        pushPublisher.publishPrivate(target.getAccountId(), PushType.PRIVATE_CHAT,
                target.getId(), target.getServerId(), "私聊", request.content().trim(), data);
    }
}
