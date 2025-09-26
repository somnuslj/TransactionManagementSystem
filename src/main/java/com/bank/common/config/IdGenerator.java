package com.bank.common.config;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class IdGenerator {
    private final Snowflake snowflake;
    @Value("${snowflake.worker-id:1}")
    long workerId;
    @Value("${snowflake.datacenter-id:1}")
    long datacenterId;

    public IdGenerator() {
        // 初始化 Snowflake 实例
        this.snowflake = IdUtil.createSnowflake(workerId, datacenterId);
    }

    /**
     * 生成 long 类型的唯一 ID
     */
    public long nextId() {
        return snowflake.nextId();
    }

    /**
     * 生成字符串类型的唯一 ID（避免前端 JS 精度丢失）
     */
    public String nextIdStr() {
        return snowflake.nextIdStr();
    }
}
