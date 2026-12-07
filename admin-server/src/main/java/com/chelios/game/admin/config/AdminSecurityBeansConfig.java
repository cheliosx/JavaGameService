package com.chelios.game.admin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 后台安全基础 Bean 配置，提供 BCrypt 密码编码器，并与 Web 配置解耦以避免循环依赖。
 */
@Configuration
public class AdminSecurityBeansConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
