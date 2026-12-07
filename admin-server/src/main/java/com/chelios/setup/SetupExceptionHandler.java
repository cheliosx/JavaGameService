package com.chelios.setup;

import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.api.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 初始化接口异常处理，保持与其他服务一致的 ApiResult 结构。
 */
@Slf4j
@RestControllerAdvice
public class SetupExceptionHandler {

    @ExceptionHandler(SetupException.class)
    @ResponseStatus(HttpStatus.OK)
    public ApiResult<Void> handleSetupException(SetupException e) {
        return ApiResult.fail(40000, e.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResult<Void> handleNoResource(NoResourceFoundException e) {
        log.debug("初始化模式资源不存在: {}", e.getResourcePath());
        return ApiResult.fail(ErrorCode.NOT_FOUND, "资源不存在");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.OK)
    public ApiResult<Void> handleUnexpected(Exception e) {
        log.error("初始化接口异常", e);
        return ApiResult.fail(50000, "初始化失败: " + e.getMessage());
    }
}
