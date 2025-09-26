package com.bank.entity.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改只允许改描述
 */
@Data
public class TransactionUpdateRequest {

    /**
     * 交易id
     */
    @NotNull(message = "交易id不能为空")
    @Min(value = 1, message = "无效的id")
    private Long id;

    /**
     * 交易编号
     */
    @NotNull(message = "交易编号不能为空")
    private String transactionId;

    /**
     * 记录描述
     */
    @Size(max = 255, message = "描述长度不能超过255位")
    private String description;
}
