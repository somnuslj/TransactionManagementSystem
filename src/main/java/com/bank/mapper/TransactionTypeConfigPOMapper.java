package com.bank.mapper;

import com.bank.entity.po.TransactionTypeConfigPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TransactionTypeConfigPOMapper {
    /**
     * 根据 typeCode 查询单条记录
     */
    TransactionTypeConfigPO selectByTypeCode(@Param("typeCode") String typeCode);

    /**
     * 查询所有交易类型
     */
    List<TransactionTypeConfigPO> selectAll();

    /**
     * 插入一条记录
     */
    int insert(TransactionTypeConfigPO config);

    /**
     * 批量插入（可选）
     */
    int insertBatch(List<TransactionTypeConfigPO> list);

    /**
     * 更新记录
     */
    int update(TransactionTypeConfigPO config);

    /**
     * 删除记录
     */
    int deleteByTypeCode(@Param("typeCode") String typeCode);
}
