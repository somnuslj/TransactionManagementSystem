package com.bank.entity.po;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易PO对象
 */
@Data
public class TransactionPO {
    /**
     * 交易信息表的主键id，自增
     */
    private Long id;

    /**
     * 交易id：添加唯一索引
     */
    private String transactionId;

    /**
     * 账户的卡id：添加普通索引
     */
    private String cardId;

    /**
     * 账户当前金额
     */
    private BigDecimal amount;

    /**
     * 本次操作金额
     */
    private BigDecimal operationAmount;

    /**
     * 交易类型
     */
    private String transactionType;

    /**
     * 描述
     */
    private String description;

    /**
     * 目标账户类型：银行卡、微信、支付宝
     */
    private String targetAccountType;

    /**
     * 目标账户的卡号
     */
    private String targetAccountCardId;

    /**
     * 目标账户人名称
     */
    private String targetAccountName;

    /**
     * 目标账户的开户行地址
     */
    private String targetAccountAddress;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

    /**
     * 假删除标记：0：未删除；1：已删除
     */
    private Integer deleteFlag = 0;
}
