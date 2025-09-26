package com.bank.entity.po;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class TransactionTypeConfigPO implements Serializable {
    @Serial
    private static final long serialVersionUID = 2993205004318313498L;
    private Long id;

    private String typeCode;

    private String direction;

    private String description;

    private LocalDateTime createTime;
}
