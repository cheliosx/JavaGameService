package com.chelios.game.gameserver.config;

import com.chelios.game.common.security.SignatureVerifier;
import com.chelios.game.common.security.SignedApiFilter;
import com.chelios.game.gameserver.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 游戏服 Web 配置，注册签名校验过滤器与全局账号状态过滤器。
 */
@Configuration
public class GameWebConfig {

    @Bean
    public FilterRegistrationBean<SignedApiFilter> signedApiFilter(SignatureVerifier verifier,
                                                                  ObjectMapper objectMapper) {
        FilterRegistrationBean<SignedApiFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SignedApiFilter(verifier, objectMapper,
                java.util.Set.of("/api/game/health")));
        registration.setUrlPatterns(List.of("/api/game/*"));
        registration.setOrder(10);
        return registration;
    }

    @Bean
    public FilterRegistrationBean<AccountStatusFilter> accountStatusFilter(AccountService accountService,
                                                                          ObjectMapper objectMapper) {
        FilterRegistrationBean<AccountStatusFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new AccountStatusFilter(accountService, objectMapper));
        registration.setUrlPatterns(List.of("/api/game/*"));
        registration.setOrder(20);
        return registration;
    }
}
