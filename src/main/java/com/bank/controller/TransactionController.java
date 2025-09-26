package com.bank.controller;

import com.bank.common.annotation.RateLimit;
import com.bank.entity.po.TransactionPO;
import com.bank.entity.request.QueryAllRequest;
import com.bank.entity.request.TransactionSaveRequest;
import com.bank.entity.request.TransactionUpdateRequest;
import com.bank.entity.response.AppResponse;
import com.bank.entity.response.PageResponse;
import com.bank.entity.vo.TransactionVO;
import com.bank.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "交易记录管理", description = "用户 CRUD 操作")
@RestController
@RequestMapping("/transaction")
public class TransactionController {
    @Autowired
    TransactionService transactionService;

    @PostMapping("/create")
    @RateLimit(limit = 1, window = 5, key = "#param.cardId", message = "5秒内最多只能提交一次交易")
    @Operation(summary = "创建交易记录", description = "返回交易记录详情")
    public AppResponse create(@Valid @RequestBody TransactionSaveRequest param) {
        TransactionPO transactionPO = transactionService.create(param);
        return AppResponse.success(transactionPO);
    }

    @PostMapping("/update")
    @RateLimit(limit = 1, window = 5, key = "#param.id", message = "5秒内最多只能提交一次修改")
    @Operation(summary = "修改交易记录", description = "返回交易记录详情")
    public AppResponse update(@Valid @RequestBody TransactionUpdateRequest param) {
        TransactionPO update = transactionService.update(param);
        return AppResponse.success(update);
    }

    @GetMapping("/delete")
    @Operation(summary = "删除交易记录", description = "")
    public AppResponse delete(@RequestParam("id") Long id) {
        transactionService.deleteById(id);
        return AppResponse.success();
    }

    @PostMapping("/queryByCondition")
    @Operation(summary = "查询交易记录", description = "分页条件查询")
    public AppResponse queryByCondition(@RequestBody QueryAllRequest queryPageRequest, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        PageResponse<TransactionVO> result = transactionService.findAll(queryPageRequest, pageNum, pageSize);
        return AppResponse.success(result);
    }

    @GetMapping("/queryDetail")
    @Operation(summary = "查询交易记录详情", description = "查询单条详情")
    public AppResponse queryDetail(@RequestParam("id") Long id) {
        TransactionVO transactionVO = transactionService.findById(id);
        return AppResponse.success(transactionVO);
    }


}
