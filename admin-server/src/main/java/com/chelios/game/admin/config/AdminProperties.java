package com.chelios.game.admin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

/**
 * 后台配置项，涵盖 JWT 密钥与有效期、跨域来源、默认管理员账号等设置。
 */
@Data
@ConfigurationProperties(prefix = "game.admin")
public class AdminProperties {

    /** HS256 密钥，必须至少 32 字节，生产通过环境变量覆盖。 */
    private String jwtSecret = "chelios-game-admin-secret-please-change-in-production-2026";

    private String issuer = "chelios-game-admin";

    private Duration tokenTtl = Duration.ofHours(8);

    private List<String> corsOrigins = List.of("http://localhost:5173", "http://127.0.0.1:5173");

    /** 默认管理员，仅在表为空时创建。 */
    private String defaultUsername = "admin";

    private String defaultPassword = "Admin@123";
}
