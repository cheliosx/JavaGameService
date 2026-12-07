package com.chelios.game.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 区服新建与编辑请求参数，包含名称、地址、渠道范围、状态、排序与推荐标记。
 */
public record GameServerRequest(
        @NotBlank(message = "区服名不能为空")
        @Size(max = 64, message = "区服名最长 64 字") String name,
        @NotBlank(message = "地址不能为空") String host,
        @Min(value = 1, message = "端口不合法")
        @Max(value = 65535, message = "端口不合法") Integer port,
        String channelScope,
        Integer status,
        Integer sortOrder,
        Boolean recommended,
        String icon,
        String description) {
}
