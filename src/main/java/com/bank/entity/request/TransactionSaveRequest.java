package com.bank.entity.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransactionSaveRequest {
    /**
     * 账户的卡id：添加普通索引
     */
    @NotBlank(message = "收款账号不能为空")
    @Size(max = 50, message = "账号长度不能超过50位")
    private String cardId;

    /**
     * 本次操作金额
     */
    @NotNull(message = "转账金额不能为空")
    @DecimalMin(value = "1.00", message = "最低转账金额为 1.00 元")
    @DecimalMax(value = "50000.00", message = "单笔转账限额 50,000 元")
    private BigDecimal operationAmount;

    /**
     * 交易类型
     */
    @NotBlank(message = "交易类型不能为空")
    private String transactionType;

    /**
     * 描述
     */
    @Size(max = 255, message = "描述长度不能超过255位")
    private String description;

    /**
     * 目标账户类型：银行卡、微信、支付宝
     */
    @Size(max = 100, message = "目标账户类型长度不能超过100位")
    private String targetAccountType;

    /**
     * 目标账户的卡号
     */
    @NotBlank(message = "目标账户卡号不能为空")
    @Size(max = 50, message = "账号长度不能超过50位")
    private String targetAccountCardId;

    /**
     * 目标账户人名称
     */
    @NotBlank(message = "目标账户用户名不能为空")
    @Size(max = 100, message = "目标账户用户名长度不能超过100位")
    private String targetAccountName;

    /**
     * 目标账户的开户行地址
     */
    @Size(max = 500, message = "目标账户地址长度不能超过500位")
    private String targetAccountAddress;
}
