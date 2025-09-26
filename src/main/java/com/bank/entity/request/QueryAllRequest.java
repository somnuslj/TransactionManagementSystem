package com.bank.entity.request;

import lombok.Data;

import java.time.LocalDate;

/**
 * 根据条件搜索交易列表的请求对象
 */
@Data
public class QueryAllRequest {

    String cardId;

    String transactionType;

    LocalDate startCreateDate;

    LocalDate endCreateDate;

    Integer deleteFlag = 0;
}
