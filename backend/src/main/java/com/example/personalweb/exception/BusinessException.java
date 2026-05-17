package com.example.personalweb.exception;

import lombok.Getter;

/**
 * 业务异常类
 * 用于封装业务层自定义异常，支持自定义错误码和错误信息
 * 由全局异常处理器统一捕获并返回标准JSON响应
 */
@Getter
public class BusinessException extends RuntimeException {
    private final int code;

    /**
     * 构造带错误码和错误信息的业务异常
     *
     * @param code    错误码
     * @param message 错误信息
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 构造带错误信息的业务异常（默认错误码400）
     *
     * @param message 错误信息
     */
    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }
}
