package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.Account;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 账号表 {@code t_account} 的 MyBatis-Plus Mapper，提供账号 CRUD 与按渠道标识查询能力。
 */
@Mapper
public interface AccountMapper extends BaseMapper<Account> {

    @Select("select * from t_account where channel = #{channel} and external_id = #{externalId} limit 1")
    Account selectByChannelAndExternalId(@Param("channel") String channel, @Param("externalId") String externalId);

    @Select("select * from t_account where channel = 'password' and username = #{username} limit 1")
    Account selectByUsername(@Param("username") String username);
}
