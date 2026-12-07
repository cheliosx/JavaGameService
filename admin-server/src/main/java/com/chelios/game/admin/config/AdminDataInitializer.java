package com.chelios.game.admin.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chelios.game.common.entity.AdminUser;
import com.chelios.game.common.mapper.AdminUserMapper;
import com.chelios.game.common.mapper.AdminUserRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 首次启动创建默认超级管理员。上线后请立即修改密码或通过环境变量注入。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminDataInitializer implements ApplicationRunner {

    private static final long SUPER_ADMIN_ROLE_ID = 1L;

    private final AdminUserMapper adminUserMapper;
    private final AdminUserRoleMapper adminUserRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties properties;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        long userCount = adminUserMapper.selectCount(null);
        if (userCount > 0) {
            return;
        }
        AdminUser admin = new AdminUser();
        admin.setUsername(properties.getDefaultUsername());
        admin.setPasswordHash(passwordEncoder.encode(properties.getDefaultPassword()));
        admin.setRealName("超级管理员");
        admin.setStatus(AdminUser.STATUS_NORMAL);
        adminUserMapper.insert(admin);
        adminUserRoleMapper.insert(admin.getId(), SUPER_ADMIN_ROLE_ID);
        log.warn("已创建默认管理员 {} / {}，请立即登录后台修改密码！",
                properties.getDefaultUsername(), properties.getDefaultPassword());
    }
}
