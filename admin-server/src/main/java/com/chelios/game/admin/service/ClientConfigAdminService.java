package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.ClientConfigRule;
import com.chelios.game.common.mapper.ClientConfigRuleMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 客户端启动配置规则管理，JSON 配置按对象校验并规范化后入库。
 */
@Service
@RequiredArgsConstructor
public class ClientConfigAdminService {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };
    private static final int MAX_CONFIG_LENGTH = 65_535;

    private final ClientConfigRuleMapper ruleMapper;
    private final ObjectMapper objectMapper;

    public List<ClientConfigRule> list() {
        return ruleMapper.selectList(new QueryWrapper<ClientConfigRule>()
                .orderByDesc("priority")
                .orderByDesc("id"));
    }

    @Transactional
    public ClientConfigRule create(ClientConfigRule input) {
        normalize(input);
        input.setId(null);
        input.setCreatedAt(LocalDateTime.now());
        ruleMapper.insert(input);
        return input;
    }

    @Transactional
    public ClientConfigRule update(Long id, ClientConfigRule input) {
        ClientConfigRule existing = ruleMapper.selectById(id);
        if (existing == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "客户端配置规则不存在");
        }
        normalize(input);
        input.setId(id);
        input.setCreatedAt(existing.getCreatedAt());
        ruleMapper.updateById(input);
        return input;
    }

    @Transactional
    public void updateStatus(Long id, int status) {
        if (status != 0 && status != 1) {
            throw new BizException(ErrorCode.PARAM_INVALID, "状态只能是 0 或 1");
        }
        if (ruleMapper.selectById(id) == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "客户端配置规则不存在");
        }
        ClientConfigRule patch = new ClientConfigRule();
        patch.setId(id);
        patch.setStatus(status);
        ruleMapper.updateById(patch);
    }

    @Transactional
    public void delete(Long id) {
        ruleMapper.deleteById(id);
    }

    private void normalize(ClientConfigRule rule) {
        if (rule == null || isBlank(rule.getName()) || isBlank(rule.getServerDomain())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "规则名称和服务器域名不能为空");
        }
        if (rule.getName().length() > 64) {
            throw new BizException(ErrorCode.PARAM_INVALID, "规则名称最长 64 字符");
        }
        if (rule.getServerDomain().length() > 512 || rule.getServerDomain().chars().anyMatch(Character::isWhitespace)) {
            throw new BizException(ErrorCode.PARAM_INVALID, "服务器域名格式不合法");
        }
        rule.setName(rule.getName().trim());
        rule.setChannelScope(normalizeScope(rule.getChannelScope()));
        rule.setPlatformScope(normalizeScope(rule.getPlatformScope()));
        rule.setPromoScope(normalizeScope(rule.getPromoScope()));
        rule.setServerDomain(rule.getServerDomain().trim());
        rule.setPriority(rule.getPriority() == null ? 0 : Math.max(0, Math.min(rule.getPriority(), 9999)));
        rule.setStatus(rule.getStatus() == null || rule.getStatus() == 1 ? 1 : 0);
        if (rule.getStartTime() != null && rule.getEndTime() != null
                && rule.getEndTime().isBefore(rule.getStartTime())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "结束时间不能早于开始时间");
        }
        rule.setConfigJson(normalizeConfig(rule.getConfigJson()));
    }

    private String normalizeScope(String scope) {
        if (isBlank(scope) || "*".equals(scope.trim())) {
            return "*";
        }
        java.util.Set<String> values = new java.util.LinkedHashSet<>();
        for (String part : scope.split(",")) {
            String value = part.trim();
            if (!value.isEmpty()) {
                values.add(value.toLowerCase(Locale.ROOT));
            }
        }
        String normalized = String.join(",", values);
        if (normalized.isEmpty()) {
            return "*";
        }
        if (normalized.length() > 255) {
            throw new BizException(ErrorCode.PARAM_INVALID, "匹配范围最长 255 字符");
        }
        return normalized;
    }

    private String normalizeConfig(String json) {
        if (isBlank(json)) {
            return "{}";
        }
        try {
            Map<String, Object> value = objectMapper.readValue(json, MAP_TYPE);
            if (value == null) {
                throw new BizException(ErrorCode.PARAM_INVALID, "配置必须是 JSON 对象");
            }
            String normalized = objectMapper.writeValueAsString(value);
            if (normalized.length() > MAX_CONFIG_LENGTH) {
                throw new BizException(ErrorCode.PARAM_INVALID, "配置 JSON 过长");
            }
            return normalized;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(ErrorCode.PARAM_INVALID, "配置必须是合法的 JSON 对象");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
