package com.bank.entity.translate;

import com.bank.entity.po.TransactionPO;
import com.bank.entity.request.TransactionSaveRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SaveRequest2PoOfTransaction {
    TransactionPO saveRequest2PO(TransactionSaveRequest saveRequest);
}
