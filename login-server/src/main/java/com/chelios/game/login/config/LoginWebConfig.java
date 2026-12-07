package com.chelios.game.login.config;

import com.chelios.game.common.security.SignatureVerifier;
import com.chelios.game.common.security.SignedApiFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

@Configuration
public class LoginWebConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    /**
     * 第三方登录服务调用（微信/抖音），超时保护避免拖垮登录接口。
     */
    @Bean
    public RestClient thirdPartyRestClient(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        return builder.requestFactory(factory).build();
    }

    /**
     * 仅对需要登录态的接口启用签名过滤器，登录/注册/区服/公告保持匿名访问。
     */
    @Bean
    public FilterRegistrationBean<SignedApiFilter> signedApiFilter(SignatureVerifier verifier,
                                                                  ObjectMapper objectMapper) {
        FilterRegistrationBean<SignedApiFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SignedApiFilter(verifier, objectMapper, java.util.Set.of()));
        registration.setUrlPatterns(List.of("/api/auth/me", "/api/auth/refresh", "/api/auth/logout"));
        registration.setOrder(10);
        return registration;
    }
}
