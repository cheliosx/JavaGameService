package com.chelios.game.common.util;

import com.chelios.game.common.channel.Channel;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 渠道可见范围（t_game_server.channel_scope / t_announcement.channel_scope）规范化。
 */
public final class ChannelScopes {

    public static final String ALL = "*";

    private ChannelScopes() {
    }

    /**
     * 接受 "*" 或逗号分隔的渠道 code，返回标准化字符串；非法渠道直接报错。
     */
    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return ALL;
        }
        Set<String> codes = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            String value = part.trim();
            if (value.isEmpty()) {
                continue;
            }
            if (ALL.equals(value)) {
                return ALL;
            }
            codes.add(Channel.fromCode(value).getCode());
        }
        return codes.isEmpty() ? ALL : String.join(",", codes);
    }

    public static boolean visibleTo(String scope, String channelCode) {
        if (scope == null || scope.isBlank() || ALL.equals(scope)) {
            return true;
        }
        return Arrays.stream(scope.split(","))
                .map(value -> value.trim())
                .anyMatch(channelCode::equals);
    }
}
