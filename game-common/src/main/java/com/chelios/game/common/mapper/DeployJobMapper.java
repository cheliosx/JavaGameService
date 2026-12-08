package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.DeployJob;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布任务 Mapper。
 */
@Mapper
public interface DeployJobMapper extends BaseMapper<DeployJob> {
}
