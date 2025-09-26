package com.bank.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流/防刷注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /**
     * 时间窗口内最多允许的请求数
     */
    int limit() default 5;

    /**
     * 时间窗口大小（秒）
     */
    int window() default 1;

    /**
     * 限流的Key，支持表达式，如：
     * "#ip"        -> 使用IP
     * "#userId"    -> 使用用户ID
     * "#request.uri" -> 使用请求路径
     */
    String key() default "#ip";

    /**
     * 提示消息
     */
    String message() default "请求过于频繁，请稍后再试";
}