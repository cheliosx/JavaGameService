package com.chelios.game.common.api;

import java.util.List;

/**
 * 管理后台分页响应。
 */
public record PageResult<T>(long total, long page, long size, List<T> records) {

    public static <T> PageResult<T> of(long total, long page, long size, List<T> records) {
        return new PageResult<>(total, page, size, records == null ? List.of() : records);
    }
}
