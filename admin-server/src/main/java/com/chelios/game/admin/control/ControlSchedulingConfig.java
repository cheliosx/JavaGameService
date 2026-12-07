package com.chelios.game.admin.control;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 开启后台定时任务，用于服务健康检查。
 */
@Configuration
@EnableScheduling
public class ControlSchedulingConfig {
}
