package com.chelios.game.login.config;

import com.chelios.game.common.security.SignatureVerifier;
import com.chelios.game.common.security.SignedApiFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * 登录服 Web 配置，注册密码编码器、第三方 HTTP 客户端、签名过滤器与跨域访问策略。
 */
@Configuration
public class LoginWebConfig implements WebMvcConfigurer {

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
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    /**
     * 第三方登录服务调用（微信/抖音），超时保护避免拖垮登录接口。
     */
    @Bean
    public RestClient thirdPartyRestClient(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3_000);
        factory.setReadTimeout(5_000);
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
