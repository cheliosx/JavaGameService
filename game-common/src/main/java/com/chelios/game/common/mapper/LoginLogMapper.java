package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录日志表 {@code t_login_log} 的 Mapper，记录并查询各渠道登录审计信息。
 */
@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {
}
