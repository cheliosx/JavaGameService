package com.chelios.game.admin.security;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;

public final class AdminContext {

    private static final ThreadLocal<AdminProfile> HOLDER = new ThreadLocal<>();

    private AdminContext() {
    }

    public static void set(AdminProfile profile) {
        HOLDER.set(profile);
    }

    public static AdminProfile get() {
        return HOLDER.get();
    }

    public static AdminProfile require() {
        AdminProfile profile = HOLDER.get();
        if (profile == null) {
            throw new BizException(ErrorCode.ADMIN_TOKEN_INVALID);
        }
        return profile;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
