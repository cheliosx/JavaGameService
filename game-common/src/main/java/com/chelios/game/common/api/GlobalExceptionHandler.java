package com.chelios.game.common.api;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理：业务异常按错误码返回，未预期异常统一兜底并记录错误日志。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ApiResult<Object> handleBiz(BizException ex) {
        log.warn("业务异常: code={}, message={}", ex.getErrorCode().getCode(), ex.getMessage());
        return ApiResult.fail(ex.getErrorCode(), ex.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ApiResult<Object> handleBind(BindException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String message = fieldError == null ? ErrorCode.PARAM_INVALID.getMessage() : fieldError.getDefaultMessage();
        return ApiResult.fail(ErrorCode.PARAM_INVALID, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ApiResult<Object> handleConstraint(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .findFirst()
                .map(v -> v.getMessage())
                .orElse(ErrorCode.PARAM_INVALID.getMessage());
        return ApiResult.fail(ErrorCode.PARAM_INVALID, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ApiResult<Object> handleUnreadable(HttpMessageNotReadableException ex) {
        log.warn("请求体解析失败: {}", ex.getMessage());
        return ApiResult.fail(ErrorCode.PARAM_INVALID, "请求体格式错误");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ApiResult<Object> handleDuplicate(DuplicateKeyException ex) {
        log.warn("唯一键冲突: {}", ex.getMessage());
        return ApiResult.fail(ErrorCode.PARAM_INVALID, "数据已存在，请勿重复提交");
    }

    @ExceptionHandler(DataAccessException.class)
    public ApiResult<Object> handleDataAccess(DataAccessException ex) {
        log.error("数据库异常", ex);
        return ApiResult.fail(ErrorCode.DB_ERROR);
    }

    /**
     * 静态资源或未知路径不存在时返回 404，避免把 favicon 等请求记录成服务端 ERROR。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResult<Object> handleNoResource(NoResourceFoundException ex) {
        log.debug("资源不存在: {}", ex.getResourcePath());
        return ApiResult.fail(ErrorCode.NOT_FOUND, "资源不存在");
    }

    @ExceptionHandler(Exception.class)
    public ApiResult<Object> handleUnknown(Exception ex) {
        log.error("未处理异常", ex);
        return ApiResult.fail(ErrorCode.SYSTEM_ERROR);
    }
}
