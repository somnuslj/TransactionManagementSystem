package com.bank.service;

import com.alibaba.fastjson.JSONObject;
import com.bank.common.config.IdGenerator;
import com.bank.common.exception.BusinessException;
import com.bank.common.exception.ExceptionType;
import com.bank.entity.po.TransactionPO;
import com.bank.entity.request.QueryAllRequest;
import com.bank.entity.request.TransactionSaveRequest;
import com.bank.entity.request.TransactionUpdateRequest;
import com.bank.entity.response.PageResponse;
import com.bank.entity.vo.TransactionVO;
import com.bank.mapper.TransactionPOMapper;
import com.bank.entity.translate.Po2VoOfTransaction;
import com.bank.entity.translate.SaveRequest2PoOfTransaction;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.platform.commons.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
public class TransactionService {

    @Autowired
    private TransactionPOMapper repository;

    @Autowired
    private Po2VoOfTransaction transactionTrans;

    @Autowired
    private SaveRequest2PoOfTransaction saveRequest2PO;

    @Autowired
    private IdGenerator idGenerator;

    @Autowired
    private TransactionTypeConfigService typeConfigService;

    @PostConstruct
    public void init() {
        TransactionPO transactionPO = new TransactionPO();
        String uuid = UUID.randomUUID().toString();
        transactionPO.setTransactionId(uuid);
        transactionPO.setCardId("1234567890098765");
        transactionPO.setAmount(new BigDecimal("12222.09"));
        transactionPO.setOperationAmount(new BigDecimal(100));
        transactionPO.setTransactionType("DEPOSIT");
        transactionPO.setTargetAccountType("银行卡");
        transactionPO.setTargetAccountCardId("123456");
        transactionPO.setTargetAccountName("liujing");
        transactionPO.setTargetAccountAddress("xian");
        transactionPO.setCreateTime(LocalDateTime.now());
        transactionPO.setUpdateTime(LocalDateTime.now());
        repository.insert(transactionPO);
        Optional<TransactionPO> transactionPO1 = repository.findByTransactionId(uuid);
        System.out.println("查询结果：" + JSONObject.toJSONString(transactionPO1));
    }

    /**
     * 创建交易
     *
     * @param transaction
     * @return
     */
    public TransactionPO create(TransactionSaveRequest transaction) {
        // 参数校验
        checkParamHandler(transaction);
        BigDecimal amountNew = getAmountNew4Create(transaction);
        // 转换对象
        log.info("start insert data");
        TransactionPO transactionPO = saveRequest2PO.saveRequest2PO(transaction);
        transactionPO.setTransactionId(idGenerator.nextIdStr());
        transactionPO.setAmount(amountNew);
        repository.insert(transactionPO);
        log.info("end insert data");
        return transactionPO;
    }

    /**
     * 跟新交易信息
     *
     * @param updateParam
     * @return
     */
    public TransactionPO update(TransactionUpdateRequest updateParam) {
        Long id = updateParam.getId();
        checkId(id);
        // 根据id和记录id双重校验数据是否存在
        Optional<TransactionPO> optionalTransactionPO = repository.findById(id);
        if (!optionalTransactionPO.isPresent() || !Objects.equals(updateParam.getTransactionId(), optionalTransactionPO.get().getTransactionId())) {
            throw new BusinessException(ExceptionType.VALIDATION_ERROR, "Cannot update. Transaction not found: " + id);
        }
        // 将修改的值设置进去
        log.info("start to update by id: {}", id);
        TransactionPO transactionPO = optionalTransactionPO.get();
        transactionPO.setDescription(updateParam.getDescription());
        repository.update(transactionPO);
        log.info("end to update by id: {}", id);
        return transactionPO;
    }

    /**
     * 删除交易信息:这里只考虑数据删除不考虑钱回退的问题
     *
     * @param id
     */
    public void deleteById(Long id) {
        checkId(id);
        Optional<TransactionPO> byId = repository.findById(id);
        // todo 这个地方应该还需要校验当前id对应的是否是当前用户的数据，因为没有牵扯到用户信息所以此处未进行校验
        // 判断数据是否存在
        if (!byId.isPresent()) {
            throw new BusinessException(ExceptionType.VALIDATION_ERROR, "Cannot delete. Transaction not found: " + id);
        }
        repository.softDelete(id);
        log.info("delete by id: {}", id);
    }

    /**
     * 根据条件分页查询交易列表
     *
     * @param queryPageRequest
     * @param pageNum
     * @param pageSize
     * @return
     */
    public PageResponse<TransactionVO> findAll(QueryAllRequest queryPageRequest, int pageNum, int pageSize) {
        if (pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize <= 0 || pageSize > 50) {
            pageSize = 10;
        }
        List<Long> idList = repository.findIdByCondition(queryPageRequest);
        PageResponse<TransactionVO> pageResponse = new PageResponse<>();
        pageResponse.setCurrentNum(pageNum);
        pageResponse.setPageSize(pageSize);
        if (CollectionUtils.isEmpty(idList)) {
            pageResponse.setTotalPages(0);
            pageResponse.setData(Collections.emptyList());
            return pageResponse;
        }
        int totalNum = idList.size();
        pageResponse.setTotalPages(totalNum);
        int start = (pageNum - 1) * pageSize;
        int end = start + pageSize;
        end = end > totalNum ? totalNum : end;
        List<Long> pageIdList = idList.subList(start, end);
        List<TransactionPO> detailsPO = repository.findByIdList(pageIdList);
        if (CollectionUtils.isNotEmpty(detailsPO)) {
            List<TransactionVO> transactionVOS = transactionTrans.po2VoBatch(detailsPO);
            pageResponse.setData(transactionVOS);
        }
        return pageResponse;
    }

    /**
     * 查询交易的单条信息详情
     *
     * @param id
     * @return
     */
    public TransactionVO findById(Long id) {
        checkId(id);
        return repository.findById(id).map(ss -> transactionTrans.po2Vo(ss))
                .orElseThrow(() -> new BusinessException(ExceptionType.VALIDATION_ERROR, "Transaction not found: " + id));
    }

    /**
     * 参数校验
     */
    private void checkParamHandler(TransactionSaveRequest param) {
        // 基础参数校验
        checkBasicParam(param);
        // todo 校验账户余额是否满足当前交易金额,应该根据账号查询当前账号余额

        // todo 校验目标账户是否正确，需要调用对应的方法查询对应目标账号是否存在且正确
    }

    /**
     * 基础参数校验
     *
     * @param param
     */
    private void checkBasicParam(TransactionSaveRequest param) {
        // 操作类型校验
        Set<String> allTypes = typeConfigService.getAllTypes();
        if (!allTypes.contains(param.getTransactionType())) {
            throw new BusinessException(ExceptionType.VALIDATION_ERROR, "The transactionType is illegal.");

        }
        if (param.getOperationAmount().compareTo(BigDecimal.ZERO) == 0) {
            log.error("operationAmount is illegal:{}", param.getOperationAmount());
            throw new BusinessException(ExceptionType.VALIDATION_ERROR, "The operationAmount is zero.");
        }
        if (StringUtils.isBlank(param.getCardId())) {
            log.error("cardId is illegal.");
            throw new BusinessException(ExceptionType.VALIDATION_ERROR, "The cardId is illegal.");
        }
        if (StringUtils.isBlank(param.getTargetAccountCardId())
                || StringUtils.isBlank(param.getTargetAccountName())
                || StringUtils.isBlank(param.getTargetAccountAddress())
                || StringUtils.isBlank(param.getTargetAccountType())) {
            log.error("targetAccountCardId/targetAccountName/targetAccountAddress or targetAccountType is illegal");
            throw new BusinessException(ExceptionType.VALIDATION_ERROR, "The target info is illegal.");
        }
    }

    /**
     * id校验
     */
    private void checkId(Long id) {
        if (id == null || id < 1) {
            throw new BusinessException(ExceptionType.VALIDATION_ERROR, "The param is illegal of " + id + " .");
        }
    }

    /**
     * 新增交易记录余额获取
     *
     * @param transaction
     * @return
     */
    private BigDecimal getAmountNew4Create(TransactionSaveRequest transaction) {
        // 获取操作类型是增还是减
        Integer numberOfDirectionByType = typeConfigService.getNumberOfDirectionByType(transaction.getTransactionType());
        if (Objects.isNull(numberOfDirectionByType)) {
            log.error("The numberOfDirectionByType is null.");
            throw new BusinessException(ExceptionType.SYSTEM_ERROR, "The system is error, please try again later.");
        }
        // 查询账户余额
        TransactionPO lastestByCardId = repository.findLastestByCardId(transaction.getCardId());
        BigDecimal amountOld = Objects.isNull(lastestByCardId) ? new BigDecimal(0) : lastestByCardId.getAmount();
        BigDecimal operationAmount = transaction.getOperationAmount().multiply(new BigDecimal(numberOfDirectionByType));
        BigDecimal amountNew = amountOld.add(operationAmount);
        if (amountNew.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ExceptionType.VALIDATION_ERROR, "The current account balance is insufficient.");
        }
        return amountNew;
    }
}
