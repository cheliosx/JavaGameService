package com.chelios.game.admin.security;

import com.chelios.game.admin.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 审计切面：记录接口、关键参数与结果。密码、令牌等敏感字段不落库。
 */
@Aspect
@Component
@RequiredArgsConstructor
public class OpLogAspect {

    private static final Set<String> SENSITIVE_PARAMS = Set.of(
            "password", "newpassword", "oldpassword", "secret", "token", "pushToken");

    private final OperationLogService operationLogService;

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint joinPoint, OpLog opLog) throws Throwable {
        try {
            Object result = joinPoint.proceed();
            operationLogService.record(opLog.module(), opLog.action(), detail(joinPoint));
            return result;
        } catch (Throwable e) {
            operationLogService.record(opLog.module(), opLog.action(),
                    detail(joinPoint) + " | 失败: " + e.getMessage());
            throw e;
        }
    }

    private String detail(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] names = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();
        Map<String, Object> safe = new LinkedHashMap<>();
        if (names != null) {
            for (int i = 0; i < names.length && i < args.length; i++) {
                String name = names[i] == null ? "" : names[i];
                if (name.toLowerCase().contains("request") || name.toLowerCase().contains("response")) {
                    continue;
                }
                if (SENSITIVE_PARAMS.contains(name.toLowerCase())) {
                    continue;
                }
                Object value = args[i];
                if (value instanceof Number || value instanceof Boolean || value instanceof CharSequence) {
                    safe.put(name, truncate(String.valueOf(value)));
                }
            }
        }
        String target = signature.getDeclaringType().getSimpleName() + "." + signature.getName();
        return target + " " + safe;
    }

    private String truncate(String value) {
        return value.length() > 200 ? value.substring(0, 200) + "..." : value;
    }
}
