package com.bank.entity.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页查询结果
 *
 * @param <T>
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    private int currentNum;

    private int pageSize;

    private long totalElements;

    private int totalPages;

    private List<T> data;
}
