package com.chelios.game.login.dto;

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
