package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.AdminOperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 后台操作日志表 {@code t_admin_operation_log} 的 Mapper，负责审计日志的写入与分页检索。
 */
@Mapper
public interface AdminOperationLogMapper extends BaseMapper<AdminOperationLog> {
}
