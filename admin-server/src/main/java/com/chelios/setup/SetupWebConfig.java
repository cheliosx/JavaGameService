package com.chelios.setup;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Objects;

/**
 * 初始化向导的跨域配置，仅允许本地前端开发端口访问。
 */
@Configuration
public class SetupWebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        registry.addMapping("/api/setup/**")
                .allowedOrigins(Objects.requireNonNull(new String[]{
                        "http://localhost:5173", "http://127.0.0.1:5173"}))
                .allowedMethods("GET", "POST", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
