package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.entity.AdminOperationLog;
import com.chelios.game.common.mapper.AdminOperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 操作日志查询服务，按模块、关键字与时间范围检索后台审计记录。
 */
@Service
@RequiredArgsConstructor
public class LogAdminService {

    private final AdminOperationLogMapper operationLogMapper;

    public PageResult<AdminOperationLog> page(int pageNo, int pageSize, String module,
                                              String keyword, LocalDateTime start, LocalDateTime end) {
        QueryWrapper<AdminOperationLog> query = new QueryWrapper<>();
        if (module != null && !module.isBlank()) {
            query.eq("module", module.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            String value = keyword.trim();
            query.and(wrapper -> wrapper.like("username", value)
                    .or().like("action", value)
                    .or().like("detail", value));
        }
        if (start != null) {
            query.ge("created_at", start);
        }
        if (end != null) {
            query.le("created_at", end);
        }
        query.orderByDesc("id");
        Page<AdminOperationLog> page = operationLogMapper.selectPage(
                new Page<>(Math.max(1, pageNo), Math.min(Math.max(1, pageSize), 100)), query);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }
}
