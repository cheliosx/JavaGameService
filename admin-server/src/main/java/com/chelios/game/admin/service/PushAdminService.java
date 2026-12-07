package com.chelios.game.admin.service;

import com.chelios.game.admin.dto.GlobalPushRequest;
import com.chelios.game.admin.dto.UserPushRequest;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.Account;
import com.chelios.game.common.mapper.AccountMapper;
import com.chelios.game.common.push.PushPublisher;
import com.chelios.game.common.push.PushType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * 后台定向/全服推送。注意：全服推送对所有在线玩家生效，公告的渠道筛选在这里不生效。
 */
@Service
@RequiredArgsConstructor
public class PushAdminService {

    private static final Set<PushType> GLOBAL_TYPES =
            EnumSet.of(PushType.SYSTEM, PushType.ANNOUNCEMENT, PushType.WORLD_CHAT);
    private static final Set<PushType> PRIVATE_TYPES =
            EnumSet.of(PushType.SYSTEM, PushType.MAIL, PushType.PRIVATE_CHAT);

    private final PushPublisher pushPublisher;
    private final AccountMapper accountMapper;

    public void global(GlobalPushRequest request) {
        PushType type = parseType(request.type(), PushType.SYSTEM, GLOBAL_TYPES);
        pushPublisher.publishGlobal(type, null, null, request.title().trim(), request.content(),
                Map.of("source", "admin", "title", request.title().trim()));
    }

    public void toUser(UserPushRequest request) {
        Account account = accountMapper.selectById(request.accountId());
        if (account == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        PushType type = parseType(request.type(), PushType.SYSTEM, PRIVATE_TYPES);
        pushPublisher.publishPrivate(request.accountId(), type, null, null,
                request.title().trim(), request.content(), Map.of(
                        "source", "admin",
                        "accountId", String.valueOf(request.accountId()),
                        "title", request.title().trim()));
    }

    private PushType parseType(String value, PushType defaultType, Set<PushType> allowed) {
        if (value == null || value.isBlank()) {
            return defaultType;
        }
        PushType type;
        try {
            type = PushType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BizException(ErrorCode.PARAM_INVALID, "不支持的推送类型: " + value);
        }
        if (!allowed.contains(type)) {
            throw new BizException(ErrorCode.PARAM_INVALID, "该推送类型不能在此场景使用");
        }
        return type;
    }
}
