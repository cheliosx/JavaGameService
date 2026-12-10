package com.chelios.game.login.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.chelios.game.common.entity.ClientConfigRule;
import com.chelios.game.common.mapper.ClientConfigRuleMapper;
import com.chelios.game.login.dto.ClientConfigRequest;
import com.chelios.game.login.dto.ClientConfigResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 按客户端渠道、平台、推广参数匹配配置规则，规则按优先级从高到低选择第一条。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClientConfigService {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };

    private final ClientConfigRuleMapper ruleMapper;
    private final ObjectMapper objectMapper;

    public ClientConfigResponse resolve(ClientConfigRequest request) {
        String channel = lower(request == null ? null : request.getChannel());
        String platform = lower(request == null ? null : request.getPlatform());
        String promoCode = lower(request == null ? null : request.getPromoCode());
        String promoChannel = lower(request == null ? null : request.getPromoChannel());
        LocalDateTime now = LocalDateTime.now();

        List<ClientConfigRule> rules = ruleMapper.selectList(new QueryWrapper<ClientConfigRule>()
                .eq("status", 1)
                .orderByDesc("priority")
                .orderByDesc("id"));
        for (ClientConfigRule rule : rules) {
            if (!active(rule, now)) {
                continue;
            }
            if (!matchesScope(rule.getChannelScope(), channel)
                    || !matchesScope(rule.getPlatformScope(), platform)
                    || !matchesPromo(rule.getPromoScope(), promoCode, promoChannel)) {
                continue;
            }
            return new ClientConfigResponse(rule.getServerDomain(), parseConfig(rule.getConfigJson()));
        }
        return new ClientConfigResponse("", Map.of());
    }

    private boolean active(ClientConfigRule rule, LocalDateTime now) {
        return (rule.getStartTime() == null || !now.isBefore(rule.getStartTime()))
                && (rule.getEndTime() == null || !now.isAfter(rule.getEndTime()));
    }

    private boolean matchesScope(String scope, String value) {
        if (isBlank(scope) || "*".equals(scope.trim())) {
            return true;
        }
        if (isBlank(value)) {
            return false;
        }
        for (String item : scope.split(",")) {
            if (item.trim().equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesPromo(String scope, String promoCode, String promoChannel) {
        if (isBlank(scope) || "*".equals(scope.trim())) {
            return true;
        }
        if (isBlank(promoCode) && isBlank(promoChannel)) {
            return false;
        }
        for (String item : scope.split(",")) {
            String candidate = item.trim();
            if (candidate.equalsIgnoreCase(promoCode) || candidate.equalsIgnoreCase(promoChannel)) {
                return true;
            }
        }
        return false;
    }

    private Map<String, Object> parseConfig(String json) {
        if (isBlank(json)) {
            return Map.of();
        }
        try {
            Map<String, Object> value = objectMapper.readValue(json, MAP_TYPE);
            return value == null ? Map.of() : new LinkedHashMap<>(value);
        } catch (Exception e) {
            log.warn("客户端配置 JSON 解析失败: {}", e.getMessage());
            return Map.of();
        }
    }

    private String lower(String value) {
        return value == null ? null : value.trim().toLowerCase();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
