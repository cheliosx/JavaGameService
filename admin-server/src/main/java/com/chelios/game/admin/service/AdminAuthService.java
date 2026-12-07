package com.chelios.game.admin.service;

import com.chelios.game.admin.config.AdminProperties;
import com.chelios.game.admin.dto.AdminLoginResponse;
import com.chelios.game.admin.dto.ChangePasswordRequest;
import com.chelios.game.admin.security.AdminProfile;
import com.chelios.game.admin.security.JwtService;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.AdminRole;
import com.chelios.game.common.entity.AdminUser;
import com.chelios.game.common.mapper.AdminUserMapper;
import com.chelios.game.common.redis.RedisKeys;
import com.chelios.game.common.util.RequestUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 后台认证：登录、权限快照加载、令牌注销、修改密码。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final AdminUserMapper adminUserMapper;
    private final AdminProfileCache profileCache;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final StringRedisTemplate redisTemplate;
    private final AdminProperties properties;
    private final OperationLogService operationLogService;

    public AdminLoginResponse login(String username, String password, HttpServletRequest request) {
        String normalized = username == null ? "" : username.trim();
        AdminUser user = adminUserMapper.selectByUsername(normalized);
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            operationLogService.record("认证", "登录失败", "用户名或密码错误：" + normalized,
                    user == null ? null : user.getId(), normalized, RequestUtils.clientIp(request));
            throw new BizException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != AdminUser.STATUS_NORMAL) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED, "管理员账号已被禁用");
        }

        AdminProfile profile = loadProfile(user);
        profileCache.put(profile);
        String token = jwtService.issue(user.getId(), user.getUsername());

        AdminUser patch = new AdminUser();
        patch.setId(user.getId());
        patch.setLastLoginAt(LocalDateTime.now());
        patch.setLastLoginIp(RequestUtils.clientIp(request));
        adminUserMapper.updateById(patch);
        operationLogService.record("认证", "登录成功", "后台登录", user.getId(),
                user.getUsername(), RequestUtils.clientIp(request));

        long expiresAt = System.currentTimeMillis() + properties.getTokenTtl().toMillis();
        return new AdminLoginResponse(token, "Bearer", expiresAt, profile);
    }

    public AdminProfile profile(long userId) {
        AdminProfile cached = profileCache.get(userId);
        if (cached != null) {
            return cached;
        }
        AdminUser user = adminUserMapper.selectById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != AdminUser.STATUS_NORMAL) {
            throw new BizException(ErrorCode.ADMIN_TOKEN_INVALID);
        }
        AdminProfile profile = loadProfile(user);
        profileCache.put(profile);
        return profile;
    }

    public void logout(String jti, long expiresAt) {
        long ttl = expiresAt - System.currentTimeMillis();
        if (ttl > 0) {
            redisTemplate.opsForValue().set(RedisKeys.ADMIN_TOKEN_BLACKLIST_PREFIX + jti,
                    "1", ttl, TimeUnit.MILLISECONDS);
        }
    }

    public boolean isBlacklisted(String jti) {
        return Boolean.TRUE.equals(
                redisTemplate.hasKey(RedisKeys.ADMIN_TOKEN_BLACKLIST_PREFIX + jti));
    }

    public void changePassword(long userId, ChangePasswordRequest request) {
        AdminUser user = adminUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.ADMIN_USER_NOT_FOUND);
        }
        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw new BizException(ErrorCode.PASSWORD_INVALID, "原密码错误");
        }
        AdminUser patch = new AdminUser();
        patch.setId(userId);
        patch.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        adminUserMapper.updateById(patch);
    }

    public void invalidateProfiles() {
        profileCache.invalidateAll();
    }

    public void invalidateProfile(long userId) {
        profileCache.invalidate(userId);
    }

    private AdminProfile loadProfile(AdminUser user) {
        List<AdminRole> roles = adminUserMapper.selectRoles(user.getId());
        List<String> permissions = adminUserMapper.selectPermissionCodes(user.getId());
        return new AdminProfile(
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                roles.stream().map(role -> role.getCode()).toList(),
                roles.stream().map(role -> role.getName()).toList(),
                Set.copyOf(permissions));
    }

    /**
     * 解析 JWT 得到 jti 与过期时间，供注销使用。
     */
    public Claims parseToken(String token) {
        try {
            return jwtService.parse(token);
        } catch (Exception e) {
            throw new BizException(ErrorCode.ADMIN_TOKEN_INVALID);
        }
    }
}
