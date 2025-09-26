package com.bank.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "交易记录信息")
@Data
public class TransactionVO {
    /**
     * 交易信息表的主键id，自增
     */
    @Schema(description = "交易唯一ID", example = "1")
    private Long id;

    /**
     * 交易id：添加唯一索引
     */
    @Schema(description = "交易唯一编号", example = "1971425460784988160")
    private String transactionId;

    /**
     * 账户的卡id：添加普通索引
     */
    @Schema(description = "账户卡号", example = "cardId_bad40fa61d17test")
    private String cardId;

    /**
     * 账户当前金额
     */
    @Schema(description = "账户余额", example = "0.00")
    private BigDecimal amount;

    /**
     * 本次操作金额
     */
    @Schema(description = "本次记录操作余额", example = "1.00")
    private BigDecimal operationAmount;

    /**
     * 交易类型
     */
    @Schema(description = "交易记录类型", example = "DEPOSIT")
    private String transactionType;

    /**
     * 描述
     */
    @Schema(description = "交易记录描述", example = "转账")
    private String description;

    /**
     * 目标账户类型：银行卡、微信、支付宝
     */
    @Schema(description = "目标账号类型", example = "银行卡")
    private String targetAccountType;

    /**
     * 目标账户的卡号
     */
    @Schema(description = "目标账号卡号", example = "1223445778906543")
    private String targetAccountCardId;

    /**
     * 目标账户人名称
     */
    @Schema(description = "目标账号用户名", example = "test")
    private String targetAccountName;

    /**
     * 目标账户的开户行地址
     */
    @Schema(description = "目标账号开户行", example = "test")
    private String targetAccountAddress;

    /**
     * 创建时间
     */
    @Schema(description = "交易创建时间", example = "2025-09-26T12:03:51.823863")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @Schema(description = "交易创建时间", example = "2025-09-26T12:03:51.823863")
    private LocalDateTime updateTime;
}
