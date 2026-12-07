package com.chelios.game.gameserver.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 游戏服角色配置，定义每区服角色上限、初始金币、世界频道冷却等参数。
 */
@Data
@ConfigurationProperties(prefix = "game.role")
public class GameRoleProperties {

    /** 每个账号在每个区服可创建的角色上限。 */
    private int maxPerServer = 4;

    /** 世界频道发言冷却。 */
    private Duration worldChatCooldown = Duration.ofSeconds(2);

    /** 新角色初始金币。 */
    private long initialGold = 1000;
}
