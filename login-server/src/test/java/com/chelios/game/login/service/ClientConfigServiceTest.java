package com.chelios.game.login.service;

import com.chelios.game.common.entity.ClientConfigRule;
import com.chelios.game.common.mapper.ClientConfigRuleMapper;
import com.chelios.game.login.dto.ClientConfigRequest;
import com.chelios.game.login.dto.ClientConfigResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 客户端配置匹配单元测试。
 */
@ExtendWith(MockitoExtension.class)
class ClientConfigServiceTest {

    @Mock
    private ClientConfigRuleMapper ruleMapper;

    @Test
    void shouldMatchChannelPlatformAndPromoRule() {
        ClientConfigRule rule = new ClientConfigRule();
        rule.setChannelScope("douyin_mini");
        rule.setPlatformScope("android");
        rule.setPromoScope("campaign_a");
        rule.setServerDomain("https://douyin.example.com");
        rule.setConfigJson("{\"share\":true,\"retry\":3}");
        rule.setStatus(1);
        when(ruleMapper.selectList(any())).thenReturn(List.of(rule));

        ClientConfigService service = new ClientConfigService(ruleMapper, new ObjectMapper());
        ClientConfigRequest request = new ClientConfigRequest();
        request.setChannel("DOUYIN_MINI");
        request.setPlatform("android");
        request.setPromoCode("campaign_a");

        ClientConfigResponse response = service.resolve(request);

        assertEquals("https://douyin.example.com", response.serverDomain());
        assertEquals(true, response.config().get("share"));
        assertEquals(3, response.config().get("retry"));
    }

    @Test
    void shouldUseWildcardRuleWhenRequestIsEmpty() {
        ClientConfigRule rule = new ClientConfigRule();
        rule.setChannelScope("*");
        rule.setPlatformScope("*");
        rule.setPromoScope("*");
        rule.setServerDomain("https://default.example.com");
        rule.setConfigJson("{}");
        rule.setStatus(1);
        when(ruleMapper.selectList(any())).thenReturn(List.of(rule));

        ClientConfigService service = new ClientConfigService(ruleMapper, new ObjectMapper());

        ClientConfigResponse response = service.resolve(null);

        assertEquals("https://default.example.com", response.serverDomain());
        assertTrue(response.config().isEmpty());
    }
}
