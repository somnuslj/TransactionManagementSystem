package com.bank.service;

import com.bank.common.config.IdGenerator;
import com.bank.common.exception.BusinessException;
import com.bank.entity.po.TransactionPO;
import com.bank.entity.request.QueryAllRequest;
import com.bank.entity.request.TransactionSaveRequest;
import com.bank.entity.request.TransactionUpdateRequest;
import com.bank.entity.response.PageResponse;
import com.bank.entity.vo.TransactionVO;
import com.bank.mapper.TransactionPOMapper;
import com.bank.translate.Po2VoOfTransaction;
import com.bank.translate.SaveRequest2PoOfTransaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionPOMapper mockRepository;
    @Mock
    private Po2VoOfTransaction mockTransactionTrans;
    @Mock
    private SaveRequest2PoOfTransaction mockSaveRequest2PO;
    @Mock
    private IdGenerator mockIdGenerator;
    @Mock
    private TransactionTypeConfigService mockTypeConfigService;

    @InjectMocks
    private TransactionService transactionServiceUnderTest;

    @Test
    void testCreate() {
        // Setup
        final TransactionSaveRequest transaction = new TransactionSaveRequest();
        transaction.setCardId("cardId");
        transaction.setOperationAmount(new BigDecimal("100.00"));
        transaction.setTransactionType("DEPOSIT");
        transaction.setTargetAccountType("targetAccountType");
        transaction.setTargetAccountCardId("targetAccountCardId");
        transaction.setTargetAccountName("targetAccountName");
        transaction.setTargetAccountAddress("targetAccountAddress");

        final TransactionPO expectedResult = new TransactionPO();
        expectedResult.setTransactionId("transactionId");
        expectedResult.setCardId("1234567890098765");
        expectedResult.setAmount(new BigDecimal("100.00"));
        expectedResult.setOperationAmount(new BigDecimal("100.00"));
        expectedResult.setTransactionType("DEPOSIT");
        expectedResult.setDescription("description");
        expectedResult.setTargetAccountType("银行卡");
        expectedResult.setTargetAccountCardId("123456");
        expectedResult.setTargetAccountName("liujing");
        expectedResult.setTargetAccountAddress("xian");
        expectedResult.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        expectedResult.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));

        when(mockTypeConfigService.getAllTypes()).thenReturn(Set.of("DEPOSIT"));
        when(mockTypeConfigService.getNumberOfDirectionByType("DEPOSIT")).thenReturn(1);

        // Configure TransactionPOMapper.findLastestByCardId(...).
        final TransactionPO transactionPO = new TransactionPO();
        transactionPO.setTransactionId("transactionId");
        transactionPO.setCardId("1234567890098765");
        transactionPO.setAmount(new BigDecimal("0.00"));
        transactionPO.setOperationAmount(new BigDecimal("100.00"));
        transactionPO.setTransactionType("DEPOSIT");
        transactionPO.setDescription("description");
        transactionPO.setTargetAccountType("银行卡");
        transactionPO.setTargetAccountCardId("123456");
        transactionPO.setTargetAccountName("liujing");
        transactionPO.setTargetAccountAddress("xian");
        transactionPO.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        transactionPO.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        when(mockRepository.findLastestByCardId("cardId")).thenReturn(transactionPO);

        // Configure SaveRequest2PoOfTransaction.saveRequest2PO(...).
        final TransactionPO transactionPO1 = new TransactionPO();
        transactionPO1.setTransactionId("transactionId");
        transactionPO1.setCardId("1234567890098765");
        transactionPO1.setAmount(new BigDecimal("0.00"));
        transactionPO1.setOperationAmount(new BigDecimal("100.00"));
        transactionPO1.setTransactionType("DEPOSIT");
        transactionPO1.setDescription("description");
        transactionPO1.setTargetAccountType("银行卡");
        transactionPO1.setTargetAccountCardId("123456");
        transactionPO1.setTargetAccountName("liujing");
        transactionPO1.setTargetAccountAddress("xian");
        transactionPO1.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        transactionPO1.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        final TransactionSaveRequest saveRequest = new TransactionSaveRequest();
        saveRequest.setCardId("cardId");
        saveRequest.setOperationAmount(new BigDecimal("100.00"));
        saveRequest.setTransactionType("DEPOSIT");
        saveRequest.setTargetAccountType("targetAccountType");
        saveRequest.setTargetAccountCardId("targetAccountCardId");
        saveRequest.setTargetAccountName("targetAccountName");
        saveRequest.setTargetAccountAddress("targetAccountAddress");
        when(mockSaveRequest2PO.saveRequest2PO(saveRequest)).thenReturn(transactionPO1);
        when(mockTypeConfigService.getAllTypes()).thenReturn(Set.of("DEPOSIT"));
        when(mockIdGenerator.nextIdStr()).thenReturn("transactionId");
        when(mockTypeConfigService.getNumberOfDirectionByType("DEPOSIT")).thenReturn(1);

        // Run the test
        final TransactionPO result = transactionServiceUnderTest.create(transaction);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);

        // Confirm TransactionPOMapper.insert(...).
        final TransactionPO transaction1 = new TransactionPO();
        transaction1.setTransactionId("transactionId");
        transaction1.setCardId("1234567890098765");
        transaction1.setAmount(new BigDecimal("100.00"));
        transaction1.setOperationAmount(new BigDecimal("100.00"));
        transaction1.setTransactionType("DEPOSIT");
        transaction1.setDescription("description");
        transaction1.setTargetAccountType("银行卡");
        transaction1.setTargetAccountCardId("123456");
        transaction1.setTargetAccountName("liujing");
        transaction1.setTargetAccountAddress("xian");
        transaction1.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        transaction1.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        verify(mockRepository).insert(transaction1);
    }

    @Test
    void testCreate_TransactionTypeConfigServiceGetAllTypesReturnsNoItems() {
        // Setup
        final TransactionSaveRequest transaction = new TransactionSaveRequest();
        transaction.setCardId("cardId");
        transaction.setOperationAmount(new BigDecimal("0.00"));
        transaction.setTransactionType("transactionType");
        transaction.setTargetAccountType("targetAccountType");
        transaction.setTargetAccountCardId("targetAccountCardId");
        transaction.setTargetAccountName("targetAccountName");
        transaction.setTargetAccountAddress("targetAccountAddress");

        when(mockTypeConfigService.getAllTypes()).thenReturn(Collections.emptySet());

        // Run the test
        assertThatThrownBy(() -> transactionServiceUnderTest.create(transaction)).isInstanceOf(BusinessException.class);
    }

    @Test
    void testUpdate() {
        // Setup
        final TransactionUpdateRequest updateParam = new TransactionUpdateRequest();
        updateParam.setId(1L);
        updateParam.setTransactionId("transactionId");
        updateParam.setDescription("description");

        final TransactionPO expectedResult = new TransactionPO();
        expectedResult.setId(1L);
        expectedResult.setTransactionId("transactionId");
        expectedResult.setCardId("1234567890098765");
        expectedResult.setAmount(new BigDecimal("0.00"));
        expectedResult.setOperationAmount(new BigDecimal("0.00"));
        expectedResult.setTransactionType("DEPOSIT");
        expectedResult.setDescription("description");
        expectedResult.setTargetAccountType("银行卡");
        expectedResult.setTargetAccountCardId("123456");
        expectedResult.setTargetAccountName("liujing");
        expectedResult.setTargetAccountAddress("xian");
        expectedResult.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        expectedResult.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));

        // Configure TransactionPOMapper.findById(...).
        final TransactionPO transactionPO = new TransactionPO();
        transactionPO.setId(1L);
        transactionPO.setTransactionId("transactionId");
        transactionPO.setCardId("1234567890098765");
        transactionPO.setAmount(new BigDecimal("0.00"));
        transactionPO.setOperationAmount(new BigDecimal("0.00"));
        transactionPO.setTransactionType("DEPOSIT");
        transactionPO.setDescription("description");
        transactionPO.setTargetAccountType("银行卡");
        transactionPO.setTargetAccountCardId("123456");
        transactionPO.setTargetAccountName("liujing");
        transactionPO.setTargetAccountAddress("xian");
        transactionPO.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        transactionPO.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        final Optional<TransactionPO> optionalTransactionPO = Optional.of(transactionPO);
        when(mockRepository.findById(1L)).thenReturn(optionalTransactionPO);

        // Run the test
        final TransactionPO result = transactionServiceUnderTest.update(updateParam);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);

        // Confirm TransactionPOMapper.update(...).
        final TransactionPO transaction = new TransactionPO();
        transaction.setId(1L);
        transaction.setTransactionId("transactionId");
        transaction.setCardId("1234567890098765");
        transaction.setAmount(new BigDecimal("0.00"));
        transaction.setOperationAmount(new BigDecimal("0.00"));
        transaction.setTransactionType("DEPOSIT");
        transaction.setDescription("description");
        transaction.setTargetAccountType("银行卡");
        transaction.setTargetAccountCardId("123456");
        transaction.setTargetAccountName("liujing");
        transaction.setTargetAccountAddress("xian");
        transaction.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        transaction.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        verify(mockRepository).update(transaction);
    }

    @Test
    void testUpdate_TransactionPOMapperFindByIdReturnsAbsent() {
        // Setup
        final TransactionUpdateRequest updateParam = new TransactionUpdateRequest();
        updateParam.setId(1L);
        updateParam.setTransactionId("transactionId");
        updateParam.setDescription("description");

        when(mockRepository.findById(1L)).thenReturn(Optional.empty());

        // Run the test
        assertThatThrownBy(() -> transactionServiceUnderTest.update(updateParam)).isInstanceOf(BusinessException.class);
    }

    @Test
    void testDeleteById() {
        // Setup
        // Configure TransactionPOMapper.findById(...).
        final TransactionPO transactionPO = new TransactionPO();
        transactionPO.setId(1L);
        transactionPO.setTransactionId("transactionId");
        transactionPO.setCardId("1234567890098765");
        transactionPO.setAmount(new BigDecimal("0.00"));
        transactionPO.setOperationAmount(new BigDecimal("0.00"));
        transactionPO.setTransactionType("DEPOSIT");
        transactionPO.setDescription("description");
        transactionPO.setTargetAccountType("银行卡");
        transactionPO.setTargetAccountCardId("123456");
        transactionPO.setTargetAccountName("liujing");
        transactionPO.setTargetAccountAddress("xian");
        transactionPO.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        transactionPO.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        final Optional<TransactionPO> optionalTransactionPO = Optional.of(transactionPO);
        when(mockRepository.findById(1L)).thenReturn(optionalTransactionPO);

        // Run the test
        transactionServiceUnderTest.deleteById(1L);

        // Verify the results
        verify(mockRepository).softDelete(1L);
    }

    @Test
    void testDeleteById_TransactionPOMapperFindByIdReturnsAbsent() {

        // Run the test
        assertThatThrownBy(() -> transactionServiceUnderTest.deleteById(0L)).isInstanceOf(BusinessException.class);
    }

    @Test
    void testFindAll() {
        // Setup
        final QueryAllRequest queryPageRequest = new QueryAllRequest();
        queryPageRequest.setCardId("cardId");
        queryPageRequest.setTransactionType("transactionType");
        queryPageRequest.setStartCreateDate(LocalDate.of(2020, 1, 1));
        queryPageRequest.setEndCreateDate(LocalDate.of(2020, 1, 1));
        queryPageRequest.setDeleteFlag(0);

        final TransactionVO transactionVO = new TransactionVO();
        transactionVO.setId(0L);
        transactionVO.setTransactionId("transactionId");
        transactionVO.setCardId("cardId");
        transactionVO.setAmount(new BigDecimal("0.00"));
        transactionVO.setOperationAmount(new BigDecimal("0.00"));
        final PageResponse<TransactionVO> expectedResult = new PageResponse<>(1, 10, 0L, 1, List.of(transactionVO));

        // Configure TransactionPOMapper.findIdByCondition(...).
        final QueryAllRequest queryAllRequest = new QueryAllRequest();
        queryAllRequest.setCardId("cardId");
        queryAllRequest.setTransactionType("transactionType");
        queryAllRequest.setStartCreateDate(LocalDate.of(2020, 1, 1));
        queryAllRequest.setEndCreateDate(LocalDate.of(2020, 1, 1));
        queryAllRequest.setDeleteFlag(0);
        when(mockRepository.findIdByCondition(queryAllRequest)).thenReturn(List.of(0L));

        // Configure TransactionPOMapper.findByIdList(...).
        final TransactionPO transactionPO = new TransactionPO();
        transactionPO.setTransactionId("transactionId");
        transactionPO.setCardId("1234567890098765");
        transactionPO.setAmount(new BigDecimal("0.00"));
        transactionPO.setOperationAmount(new BigDecimal("0.00"));
        transactionPO.setTransactionType("DEPOSIT");
        transactionPO.setDescription("description");
        transactionPO.setTargetAccountType("银行卡");
        transactionPO.setTargetAccountCardId("123456");
        transactionPO.setTargetAccountName("liujing");
        transactionPO.setTargetAccountAddress("xian");
        transactionPO.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        transactionPO.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        final List<TransactionPO> transactionPOS = List.of(transactionPO);
        when(mockRepository.findByIdList(List.of(0L))).thenReturn(transactionPOS);

        // Configure Po2VoOfTransaction.po2VoBatch(...).
        final TransactionVO transactionVO1 = new TransactionVO();
        transactionVO1.setId(0L);
        transactionVO1.setTransactionId("transactionId");
        transactionVO1.setCardId("cardId");
        transactionVO1.setAmount(new BigDecimal("0.00"));
        transactionVO1.setOperationAmount(new BigDecimal("0.00"));
        final List<TransactionVO> transactionVOS = List.of(transactionVO1);
        final TransactionPO transactionPO1 = new TransactionPO();
        transactionPO1.setTransactionId("transactionId");
        transactionPO1.setCardId("1234567890098765");
        transactionPO1.setAmount(new BigDecimal("0.00"));
        transactionPO1.setOperationAmount(new BigDecimal("0.00"));
        transactionPO1.setTransactionType("DEPOSIT");
        transactionPO1.setDescription("description");
        transactionPO1.setTargetAccountType("银行卡");
        transactionPO1.setTargetAccountCardId("123456");
        transactionPO1.setTargetAccountName("liujing");
        transactionPO1.setTargetAccountAddress("xian");
        transactionPO1.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        transactionPO1.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        final List<TransactionPO> poList = List.of(transactionPO1);
        when(mockTransactionTrans.po2VoBatch(poList)).thenReturn(transactionVOS);

        // Run the test
        final PageResponse<TransactionVO> result = transactionServiceUnderTest.findAll(queryPageRequest, 0, 0);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testFindAll_TransactionPOMapperFindIdByConditionReturnsNoItems() {
        // Setup
        final QueryAllRequest queryPageRequest = new QueryAllRequest();
        queryPageRequest.setCardId("cardId");
        queryPageRequest.setTransactionType("transactionType");
        queryPageRequest.setStartCreateDate(LocalDate.of(2020, 1, 1));
        queryPageRequest.setEndCreateDate(LocalDate.of(2020, 1, 1));
        queryPageRequest.setDeleteFlag(0);

        final TransactionVO transactionVO = new TransactionVO();
        transactionVO.setId(0L);
        transactionVO.setTransactionId("transactionId");
        transactionVO.setCardId("cardId");
        transactionVO.setAmount(new BigDecimal("0.00"));
        transactionVO.setOperationAmount(new BigDecimal("0.00"));
        final PageResponse<TransactionVO> expectedResult = new PageResponse<>(1, 10, 0L, 0, List.of());

        // Configure TransactionPOMapper.findIdByCondition(...).
        final QueryAllRequest queryAllRequest = new QueryAllRequest();
        queryAllRequest.setCardId("cardId");
        queryAllRequest.setTransactionType("transactionType");
        queryAllRequest.setStartCreateDate(LocalDate.of(2020, 1, 1));
        queryAllRequest.setEndCreateDate(LocalDate.of(2020, 1, 1));
        queryAllRequest.setDeleteFlag(0);
        when(mockRepository.findIdByCondition(queryAllRequest)).thenReturn(Collections.emptyList());

        // Run the test
        final PageResponse<TransactionVO> result = transactionServiceUnderTest.findAll(queryPageRequest, 0, 0);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testFindAll_TransactionPOMapperFindByIdListReturnsNoItems() {
        // Setup
        final QueryAllRequest queryPageRequest = new QueryAllRequest();
        queryPageRequest.setCardId("cardId");
        queryPageRequest.setTransactionType("transactionType");
        queryPageRequest.setStartCreateDate(LocalDate.of(2020, 1, 1));
        queryPageRequest.setEndCreateDate(LocalDate.of(2020, 1, 1));
        queryPageRequest.setDeleteFlag(0);

        final TransactionVO transactionVO = new TransactionVO();
        transactionVO.setId(0L);
        transactionVO.setTransactionId("transactionId");
        transactionVO.setCardId("cardId");
        transactionVO.setAmount(new BigDecimal("0.00"));
        transactionVO.setOperationAmount(new BigDecimal("0.00"));
        final PageResponse<TransactionVO> expectedResult = new PageResponse<>(1, 10, 0L, 1, null);

        // Configure TransactionPOMapper.findIdByCondition(...).
        final QueryAllRequest queryAllRequest = new QueryAllRequest();
        queryAllRequest.setCardId("cardId");
        queryAllRequest.setTransactionType("transactionType");
        queryAllRequest.setStartCreateDate(LocalDate.of(2020, 1, 1));
        queryAllRequest.setEndCreateDate(LocalDate.of(2020, 1, 1));
        queryAllRequest.setDeleteFlag(0);
        when(mockRepository.findIdByCondition(queryAllRequest)).thenReturn(List.of(0L));

        when(mockRepository.findByIdList(List.of(0L))).thenReturn(Collections.emptyList());

        // Run the test
        final PageResponse<TransactionVO> result = transactionServiceUnderTest.findAll(queryPageRequest, 0, 0);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testFindAll_Po2VoOfTransactionReturnsNoItems() {
        // Setup
        final QueryAllRequest queryPageRequest = new QueryAllRequest();
        queryPageRequest.setCardId("cardId");
        queryPageRequest.setTransactionType("transactionType");
        queryPageRequest.setStartCreateDate(LocalDate.of(2020, 1, 1));
        queryPageRequest.setEndCreateDate(LocalDate.of(2020, 1, 1));
        queryPageRequest.setDeleteFlag(0);

        final TransactionVO transactionVO = new TransactionVO();
        transactionVO.setId(1L);
        transactionVO.setTransactionId("transactionId");
        transactionVO.setCardId("cardId");
        transactionVO.setAmount(new BigDecimal("0.00"));
        transactionVO.setOperationAmount(new BigDecimal("0.00"));
        final PageResponse<TransactionVO> expectedResult = new PageResponse<>(1, 10, 0L, 1, List.of());

        // Configure TransactionPOMapper.findIdByCondition(...).
        final QueryAllRequest queryAllRequest = new QueryAllRequest();
        queryAllRequest.setCardId("cardId");
        queryAllRequest.setTransactionType("transactionType");
        queryAllRequest.setStartCreateDate(LocalDate.of(2020, 1, 1));
        queryAllRequest.setEndCreateDate(LocalDate.of(2020, 1, 1));
        queryAllRequest.setDeleteFlag(0);
        when(mockRepository.findIdByCondition(queryAllRequest)).thenReturn(List.of(0L));

        // Configure TransactionPOMapper.findByIdList(...).
        final TransactionPO transactionPO = new TransactionPO();
        transactionPO.setTransactionId("transactionId");
        transactionPO.setCardId("1234567890098765");
        transactionPO.setAmount(new BigDecimal("0.00"));
        transactionPO.setOperationAmount(new BigDecimal("0.00"));
        transactionPO.setTransactionType("DEPOSIT");
        transactionPO.setDescription("description");
        transactionPO.setTargetAccountType("银行卡");
        transactionPO.setTargetAccountCardId("123456");
        transactionPO.setTargetAccountName("liujing");
        transactionPO.setTargetAccountAddress("xian");
        transactionPO.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        transactionPO.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        final List<TransactionPO> transactionPOS = List.of(transactionPO);
//        when(mockRepository.findByIdList(List.of(1L))).thenReturn(transactionPOS);

        // Configure Po2VoOfTransaction.po2VoBatch(...).
        final TransactionPO transactionPO1 = new TransactionPO();
        transactionPO1.setId(1L);
        transactionPO1.setTransactionId("transactionId");
        transactionPO1.setCardId("1234567890098765");
        transactionPO1.setAmount(new BigDecimal("0.00"));
        transactionPO1.setOperationAmount(new BigDecimal("0.00"));
        transactionPO1.setTransactionType("DEPOSIT");
        transactionPO1.setDescription("description");
        transactionPO1.setTargetAccountType("银行卡");
        transactionPO1.setTargetAccountCardId("123456");
        transactionPO1.setTargetAccountName("liujing");
        transactionPO1.setTargetAccountAddress("xian");
        transactionPO1.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        transactionPO1.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        final List<TransactionPO> poList = List.of(transactionPO1);
        when(mockTransactionTrans.po2VoBatch(poList)).thenReturn(Collections.emptyList());
        when(mockRepository.findByIdList(Arrays.asList(0L))).thenReturn(poList);
        // Run the test
        final PageResponse<TransactionVO> result = transactionServiceUnderTest.findAll(queryPageRequest, 1, 10);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testFindById() {
        // Setup
        final TransactionVO expectedResult = new TransactionVO();
        expectedResult.setId(1L);
        expectedResult.setTransactionId("transactionId");
        expectedResult.setCardId("cardId");
        expectedResult.setAmount(new BigDecimal("0.00"));
        expectedResult.setOperationAmount(new BigDecimal("0.00"));

        // Configure TransactionPOMapper.findById(...).
        final TransactionPO transactionPO = new TransactionPO();
        transactionPO.setTransactionId("transactionId");
        transactionPO.setCardId("1234567890098765");
        transactionPO.setAmount(new BigDecimal("0.00"));
        transactionPO.setOperationAmount(new BigDecimal("0.00"));
        transactionPO.setTransactionType("DEPOSIT");
        transactionPO.setDescription("description");
        transactionPO.setTargetAccountType("银行卡");
        transactionPO.setTargetAccountCardId("123456");
        transactionPO.setTargetAccountName("liujing");
        transactionPO.setTargetAccountAddress("xian");
        transactionPO.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        transactionPO.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        final Optional<TransactionPO> optionalTransactionPO = Optional.of(transactionPO);
        when(mockRepository.findById(1L)).thenReturn(optionalTransactionPO);

        // Configure Po2VoOfTransaction.po2Vo(...).
        final TransactionVO transactionVO = new TransactionVO();
        transactionVO.setId(1L);
        transactionVO.setTransactionId("transactionId");
        transactionVO.setCardId("cardId");
        transactionVO.setAmount(new BigDecimal("0.00"));
        transactionVO.setOperationAmount(new BigDecimal("0.00"));
        final TransactionPO po = new TransactionPO();
        po.setTransactionId("transactionId");
        po.setCardId("1234567890098765");
        po.setAmount(new BigDecimal("0.00"));
        po.setOperationAmount(new BigDecimal("0.00"));
        po.setTransactionType("DEPOSIT");
        po.setDescription("description");
        po.setTargetAccountType("银行卡");
        po.setTargetAccountCardId("123456");
        po.setTargetAccountName("liujing");
        po.setTargetAccountAddress("xian");
        po.setCreateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        po.setUpdateTime(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
        when(mockTransactionTrans.po2Vo(po)).thenReturn(transactionVO);

        // Run the test
        final TransactionVO result = transactionServiceUnderTest.findById(1L);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testFindById_TransactionPOMapperReturnsAbsent() {
        // Setup
        when(mockRepository.findById(1L)).thenReturn(Optional.empty());

        // Run the test
        assertThatThrownBy(() -> transactionServiceUnderTest.findById(1L)).isInstanceOf(BusinessException.class);
    }
}
