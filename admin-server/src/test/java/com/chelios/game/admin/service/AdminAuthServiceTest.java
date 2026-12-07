package com.chelios.game.admin.service;

import com.chelios.game.admin.config.AdminProperties;
import com.chelios.game.admin.dto.AdminLoginResponse;
import com.chelios.game.admin.security.AdminProfile;
import com.chelios.game.admin.security.JwtService;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.AdminRole;
import com.chelios.game.common.entity.AdminUser;
import com.chelios.game.common.mapper.AdminUserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 后台认证服务单元测试，覆盖登录成功、密码错误、禁用账号与注销黑名单写入。
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class AdminAuthServiceTest {

    @Mock
    private AdminUserMapper adminUserMapper;

    @Mock
    private AdminProfileCache profileCache;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private AdminProperties properties;

    @Mock
    private OperationLogService operationLogService;

    @InjectMocks
    private AdminAuthService authService;

    private AdminUser user;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        user = new AdminUser();
        user.setId(1L);
        user.setUsername("admin");
        user.setPasswordHash("hash");
        user.setRealName("超级管理员");
        user.setStatus(AdminUser.STATUS_NORMAL);
        request = new MockHttpServletRequest();
        request.setRemoteAddr("127.0.0.1");
    }

    @Test
    void loginShouldIssueTokenAndCacheProfile() {
        when(adminUserMapper.selectByUsername("admin")).thenReturn(user);
        when(passwordEncoder.matches("Admin@123", "hash")).thenReturn(true);
        when(adminUserMapper.selectRoles(1L)).thenReturn(List.of(role("SUPER_ADMIN", "超级管理员")));
        when(adminUserMapper.selectPermissionCodes(1L)).thenReturn(List.of("dashboard:view"));
        when(jwtService.issue(1L, "admin")).thenReturn("jwt-token");
        when(properties.getTokenTtl()).thenReturn(Duration.ofHours(8));

        AdminLoginResponse response = authService.login("admin", "Admin@123", request);

        assertEquals("jwt-token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals(1L, response.profile().id());
        assertEquals(Set.of("dashboard:view"), response.profile().permissions());
        verify(profileCache).put(any(AdminProfile.class));
        verify(adminUserMapper).updateById(any(AdminUser.class));
    }

    @Test
    void wrongPasswordShouldThrowUnauthorized() {
        when(adminUserMapper.selectByUsername("admin")).thenReturn(user);
        when(passwordEncoder.matches("bad", "hash")).thenReturn(false);

        BizException error = assertThrows(BizException.class,
                () -> authService.login("admin", "bad", request));

        assertEquals(ErrorCode.UNAUTHORIZED, error.getErrorCode());
        verify(jwtService, never()).issue(anyLong(), anyString());
    }

    @Test
    void disabledAccountShouldBeRejected() {
        user.setStatus(AdminUser.STATUS_DISABLED);
        when(adminUserMapper.selectByUsername("admin")).thenReturn(user);
        when(passwordEncoder.matches("Admin@123", "hash")).thenReturn(true);

        BizException error = assertThrows(BizException.class,
                () -> authService.login("admin", "Admin@123", request));

        assertEquals(ErrorCode.ACCOUNT_DISABLED, error.getErrorCode());
    }

    @Test
    void logoutShouldWriteBlacklistWithRemainingTtl() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        authService.logout("jti-1", System.currentTimeMillis() + 60_000);

        verify(valueOperations).set(startsWith("admin:token:blacklist:jti-1"), eq("1"),
                anyLong(), eq(TimeUnit.MILLISECONDS));
    }

    @Test
    void expiredLogoutShouldSkipBlacklist() {
        authService.logout("jti-1", System.currentTimeMillis() - 1);

        verify(redisTemplate, never()).opsForValue();
    }

    private AdminRole role(String code, String name) {
        AdminRole role = new AdminRole();
        role.setId(1L);
        role.setCode(code);
        role.setName(name);
        return role;
    }
}
