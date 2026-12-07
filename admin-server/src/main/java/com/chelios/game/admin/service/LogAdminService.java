package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.entity.AdminOperationLog;
import com.chelios.game.common.mapper.AdminOperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LogAdminService {

    private final AdminOperationLogMapper operationLogMapper;

    public PageResult<AdminOperationLog> page(int pageNo, int pageSize, String module,
                                              String keyword, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<AdminOperationLog> query = new LambdaQueryWrapper<>();
        if (module != null && !module.isBlank()) {
            query.eq(AdminOperationLog::getModule, module.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            String value = keyword.trim();
            query.and(wrapper -> wrapper.like(AdminOperationLog::getUsername, value)
                    .or().like(AdminOperationLog::getAction, value)
                    .or().like(AdminOperationLog::getDetail, value));
        }
        if (start != null) {
            query.ge(AdminOperationLog::getCreatedAt, start);
        }
        if (end != null) {
            query.le(AdminOperationLog::getCreatedAt, end);
        }
        query.orderByDesc(AdminOperationLog::getId);
        Page<AdminOperationLog> page = operationLogMapper.selectPage(
                new Page<>(Math.max(1, pageNo), Math.min(Math.max(1, pageSize), 100)), query);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }
}
