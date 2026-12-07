package com.chelios.game.admin.security;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/**
 * 权限切面：接口声明 @RequirePermission，当前管理员权限快照必须包含该权限。
 */
@Aspect
@Component
public class PermissionAspect {

    @Before("@annotation(requirePermission)")
    public void check(RequirePermission requirePermission) {
        AdminProfile profile = AdminContext.require();
        if (!profile.hasPermission(requirePermission.value())) {
            throw new BizException(ErrorCode.PERMISSION_DENIED,
                    "缺少权限: " + requirePermission.value());
        }
    }
}
