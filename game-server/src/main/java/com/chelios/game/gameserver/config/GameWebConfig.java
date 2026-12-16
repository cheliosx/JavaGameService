package com.chelios.game.gameserver.config;

import com.chelios.game.common.security.SignatureVerifier;
import com.chelios.game.common.security.SignedApiFilter;
import com.chelios.game.gameserver.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * 游戏服 Web 配置，注册签名校验过滤器、全局账号状态过滤器与跨域访问策略。
 */
@Configuration
public class GameWebConfig implements WebMvcConfigurer {

    /**
     * 允许跨域的来源模式。默认放开本机 Cocos 浏览器预览（localhost / 127.0.0.1 任意端口），
     * 生产环境可通过 game.cors.allowed-origin-patterns 或环境变量收紧为正式 H5 域名。
     */
    @Value("${game.cors.allowed-origin-patterns:http://localhost:[*],http://127.0.0.1:[*],http://localhost:7456,http://127.0.0.1:7456}")
    private String[] allowedOriginPatterns = new String[]{
            "http://localhost:[*]", "http://127.0.0.1:[*]",
            "http://localhost:7456", "http://127.0.0.1:7456"
    };

    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns(allowedOriginPatterns)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }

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
