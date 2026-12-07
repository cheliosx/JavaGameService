package com.chelios.game.login.dto;

/**
 * 区服视图对象，承载区服名称、连接地址、推荐标记、状态与描述。
 */
public record ServerVO(
        Long id,
        String name,
        String host,
        Integer port,
        Boolean recommended,
        Integer status,
        String icon,
        String description) {
}
