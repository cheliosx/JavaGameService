package com.chelios.game.admin.service;

import com.chelios.game.admin.security.AdminContext;
import com.chelios.game.admin.security.AdminProfile;
import com.chelios.game.common.entity.AdminOperationLog;
import com.chelios.game.common.mapper.AdminOperationLogMapper;
import com.chelios.game.common.util.RequestUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 后台操作审计。写入失败只记录告警，不影响业务。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final AdminOperationLogMapper operationLogMapper;

    public void record(String module, String action, String detail) {
        AdminProfile profile = AdminContext.get();
        HttpServletRequest request = currentRequest();
        record(module, action, detail,
                profile == null ? null : profile.id(),
                profile == null ? "" : profile.username(),
                RequestUtils.clientIp(request));
    }

    public void record(String module, String action, String detail,
                       Long adminUserId, String username, String ip) {
        try {
            AdminOperationLog log = new AdminOperationLog();
            log.setAdminUserId(adminUserId);
            log.setUsername(username == null ? "" : username);
            log.setModule(module);
            log.setAction(action);
            log.setDetail(truncate(detail, 2000));
            log.setIp(ip == null ? "" : ip);
            log.setCreatedAt(LocalDateTime.now());
            operationLogMapper.insert(log);
        } catch (Exception e) {
            log.warn("操作日志写入失败: module={}, action={}", module, action, e);
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
