package com.chelios.game.admin.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.entity.ClientConfigRule;
import com.chelios.game.common.mapper.ClientConfigRuleMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * 客户端配置后台管理校验测试。
 */
@ExtendWith(MockitoExtension.class)
class ClientConfigAdminServiceTest {

    @Mock
    private ClientConfigRuleMapper ruleMapper;

    @Test
    void scopeAndConfigShouldBeNormalized() {
        when(ruleMapper.insert(org.mockito.ArgumentMatchers.any(ClientConfigRule.class))).thenReturn(1);
        ClientConfigAdminService service = new ClientConfigAdminService(ruleMapper, new ObjectMapper());
        ClientConfigRule rule = new ClientConfigRule();
        rule.setName("测试规则");
        rule.setChannelScope(" Wechat_Mini,wechat_mini ");
        rule.setPlatformScope("");
        rule.setPromoScope(" A,B ");
        rule.setServerDomain("https://game.example.com");
        rule.setConfigJson("{ \"enable\": true }");

        ClientConfigRule saved = service.create(rule);

        assertEquals("wechat_mini", saved.getChannelScope());
        assertEquals("*", saved.getPlatformScope());
        assertEquals("a,b", saved.getPromoScope());
        assertEquals("{\"enable\":true}", saved.getConfigJson());
    }

    @Test
    void invalidJsonShouldBeRejected() {
        ClientConfigAdminService service = new ClientConfigAdminService(ruleMapper, new ObjectMapper());
        ClientConfigRule rule = new ClientConfigRule();
        rule.setName("测试规则");
        rule.setServerDomain("https://game.example.com");
        rule.setConfigJson("not-json");

        BizException error = assertThrows(BizException.class, () -> service.create(rule));
        assertEquals("配置必须是合法的 JSON 对象", error.getMessage());
    }
}
