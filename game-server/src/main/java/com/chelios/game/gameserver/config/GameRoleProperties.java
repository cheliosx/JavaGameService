package com.chelios.game.gameserver.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 游戏服角色配置，定义新角色初始金币与世界频道冷却等参数。
 */
@Data
@ConfigurationProperties(prefix = "game.role")
public class GameRoleProperties {

    /** 世界频道发言冷却。 */
    private Duration worldChatCooldown = Duration.ofSeconds(2);

    /** 新角色初始金币。 */
    private long initialGold = 1000;
}
