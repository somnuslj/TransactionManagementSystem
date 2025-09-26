package com.bank.common.exception;

/**
 * 系统异常类型枚举类
 */
public enum ExceptionType {
    BUSINESS_ERROR(1000, "业务异常"),
    VALIDATION_ERROR(2000, "参数校验异常"),
    SYSTEM_ERROR(9999, "系统内部异常"),
    ;

    private final int code;
    private final String description;

    ExceptionType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
