package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.DeployServer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布目标服务器 Mapper。
 */
@Mapper
public interface DeployServerMapper extends BaseMapper<DeployServer> {
}
