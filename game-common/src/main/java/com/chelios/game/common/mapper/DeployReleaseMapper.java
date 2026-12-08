package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.DeployRelease;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布版本制品 Mapper。
 */
@Mapper
public interface DeployReleaseMapper extends BaseMapper<DeployRelease> {
}
