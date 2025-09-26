package com.bank.service;

import com.bank.common.cache.TransactionTypeCacheConfig;
import com.bank.entity.po.TransactionTypeConfigPO;
import com.bank.mapper.TransactionTypeConfigPOMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TransactionTypeConfigService {
    static final String CREDIT = "CREDIT";
    static final String DEBIT = "DEBIT";

    @Autowired
    private TransactionTypeCacheConfig transactionTypeCacheConfig;


    /**
     * 获取当前类型的加还是减
     *
     * @param type
     * @return
     */
    public Integer getNumberOfDirectionByType(String type) {
        List<TransactionTypeConfigPO> transactionTypeConfigPOS = transactionTypeCacheConfig.getAllTransactionTypes();
        if (CollectionUtils.isEmpty(transactionTypeConfigPOS)) {
            return null;
        }
        Optional<String> directionOptional = transactionTypeConfigPOS.stream()
                .filter(ss -> ss.getTypeCode().equals(type))
                .findAny()
                .map(ss -> ss.getDirection());
        if (directionOptional.isPresent()) {
            String direction = directionOptional.get();
            switch (direction) {
                case CREDIT:
                    return 1;
                case DEBIT:
                    return -1;
                default:
                    return null;
            }
        }
        return null;
    }

    /**
     * 获取所有类型
     *
     * @return
     */
    public Set<String> getAllTypes() {
        List<TransactionTypeConfigPO> transactionTypeConfigPOS = transactionTypeCacheConfig.getAllTransactionTypes();
        if (CollectionUtils.isEmpty(transactionTypeConfigPOS)) {
            return new HashSet<>();
        }
        return transactionTypeConfigPOS.stream()
                .map(ss -> ss.getTypeCode())
                .collect(Collectors.toSet());
    }
}
