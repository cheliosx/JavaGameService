package com.chelios.setup;

/**
 * 初始化向导可读错误，由异常处理器转换为统一响应。
 */
public class SetupException extends RuntimeException {

    public SetupException(String message) {
        super(message);
    }
}
