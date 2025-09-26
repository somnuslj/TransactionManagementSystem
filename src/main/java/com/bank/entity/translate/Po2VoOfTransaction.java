package com.bank.entity.translate;

import com.bank.entity.po.TransactionPO;
import com.bank.entity.vo.TransactionVO;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 对象之间转换类
 */
@Mapper(componentModel = "spring")
public interface Po2VoOfTransaction {
    TransactionVO po2Vo(TransactionPO po);

    List<TransactionVO> po2VoBatch(List<TransactionPO> poList);
}
