package com.chelios.game.common.api;

import java.util.List;

/**
 * 通用分页响应模型，统一封装总数、页码、页大小与当前页记录。
 */
public record PageResult<T>(long total, long page, long size, List<T> records) {

    public static <T> PageResult<T> of(long total, long page, long size, List<T> records) {
        return new PageResult<>(total, page, size, records == null ? List.of() : records);
    }
}
