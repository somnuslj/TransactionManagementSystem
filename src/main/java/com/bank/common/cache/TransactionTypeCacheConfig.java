package com.bank.common.cache;

import com.bank.entity.po.TransactionTypeConfigPO;
import com.bank.mapper.TransactionTypeConfigPOMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@Slf4j
public class TransactionTypeCacheConfig {
    @Autowired
    TransactionTypeConfigPOMapper transactionTypeConfigPOMapper;

    @Cacheable(value = TransactionTypeConfigCacheManager.TRANSACTION_TYPE_CONFIG_CACHE_NAME,
            key = "T(com.bank.common.cache.TransactionTypeConfigCacheManager).TRANSACTION_TYPE_CONFIG_CACHE_KEY")
    public List<TransactionTypeConfigPO> getAllTransactionTypes() {
        log.warn("缓存未命中，正在从 service 加载数据...");
        return transactionTypeConfigPOMapper.selectAll();
    }

    // 强制刷新缓存（可选）
    @CacheEvict(value = TransactionTypeConfigCacheManager.TRANSACTION_TYPE_CONFIG_CACHE_KEY, allEntries = true)
    public void refreshTransactionTypesCache() {
        log.warn("缓存已清除，下次调用将重新加载");
    }

}
