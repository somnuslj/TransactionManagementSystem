package com.bank.mapper;

import com.bank.entity.po.TransactionPO;
import com.bank.entity.request.QueryAllRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TransactionPOMapper {
    int insert(TransactionPO transaction);

    Optional<TransactionPO> findById(Long id);

    Optional<TransactionPO> findByTransactionId(String transactionId);

    TransactionPO findLastestByCardId(String cardId);

    List<Long> findIdByCondition(@Param("queryAllRequest") QueryAllRequest queryAllRequest);

    int update(TransactionPO transaction);

    int softDelete(Long id);

    int batchSoftDelete(List<Long> ids);

    List<TransactionPO> findByIdList(@Param("idList") List<Long> pageIdList);
}
