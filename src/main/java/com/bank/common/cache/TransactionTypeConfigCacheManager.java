package com.bank.common.cache;

import com.bank.mapper.TransactionTypeConfigPOMapper;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

@Configuration
public class TransactionTypeConfigCacheManager {

    public static final String TRANSACTION_TYPE_CONFIG_CACHE_NAME = "transactionTypes";

    public static final String TRANSACTION_TYPE_CONFIG_CACHE_KEY = "ALL_TYPES";

    public static final int EXPIRE_TIME = 30;


    @Autowired
    private TransactionTypeConfigPOMapper transactionTypeConfigPOMapper;

    @Bean
    public CacheManager cacheManagerOfTransactionTypeConfig() {
        // 创建 LoadingCache 实例
        LoadingCache<Object, Object> loadingCache = Caffeine.newBuilder()
                .expireAfterWrite(EXPIRE_TIME, TimeUnit.MINUTES)
                .refreshAfterWrite(EXPIRE_TIME - 1, TimeUnit.MINUTES)
                .maximumSize(1)
                .recordStats()
                .build(key -> {
                    if (TRANSACTION_TYPE_CONFIG_CACHE_KEY.equals(key)) {
                        return transactionTypeConfigPOMapper.selectAll(); // 只加载一次
                    }
                    return Collections.emptyList();
                });
        // 将 LoadingCache 包装为 Spring 的 Cache 实现
        CaffeineCache caffeineCache = new CaffeineCache(TRANSACTION_TYPE_CONFIG_CACHE_NAME, loadingCache);

        // 使用 SimpleCacheManager 管理自定义的 Cache
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        cacheManager.setCaches(Collections.singletonList(caffeineCache));
        return cacheManager;
    }
}
