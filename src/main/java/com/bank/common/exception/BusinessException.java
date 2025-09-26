package com.bank.common.exception;

public class BusinessException extends RuntimeException {
    private final ExceptionType type;
    private final String message;

    // 构造函数1：只传异常类型（使用默认消息）
    public BusinessException(ExceptionType type) {
        super(type.getDescription());
        this.type = type;
        this.message = type.getDescription();
    }

    // 构造函数2：传异常类型 + 自定义消息
    public BusinessException(ExceptionType type, String message) {
        super(message);
        this.type = type;
        this.message = message;
    }

    // 构造函数3：传异常类型 + 自定义消息 + 原始异常
    public BusinessException(ExceptionType type, String message, Throwable cause) {
        super(message, cause);
        this.type = type;
        this.message = message;
    }

    // getter 方法
    public ExceptionType getType() {
        return type;
    }

    @Override
    public String getMessage() {
        return message;
    }

    // 可选：返回错误码
    public int getErrorCode() {
        return type.getCode();
    }

    // 可选：返回错误描述
    public String getErrorDescription() {
        return type.getDescription();
    }
}
