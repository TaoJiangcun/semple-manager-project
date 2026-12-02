package com.semple.manager.base.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.enums.OceanTransferStatusEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.service.ocean.impl.WalletSecondTransRecordServiceImpl;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.req.TransactionDetailsPointReqVo;
import com.semple.manager.base.vo.req.tx.QueryTxWalletTransReqVo;
import com.semple.manager.base.vo.resp.EnterOrderTransactionDetailsRespVo;
import com.semple.manager.base.vo.resp.EnterOrderTransferRecordRespVo;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.utils.util.GlobalConstant;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 验证钱包补录的资金选项同时控制客户和代理商，并验证删除时按原流水冲回。
 *
 * @author  hyacinther
 * @date    2026/11/02
 */
class WalletSecondTransRecordFundsTest {

    @Mock private AgentReserveAcctCalculateService agentReserveAcctCalculateService;
    @Mock private AgentReserveAcctMapper agentReserveAcctMapper;
    @Mock private AgentReserveAcctTranDetailMapper agentReserveAcctTranDetailMapper;
    @Mock private CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;
    @Mock private CustomerBillMapper customerBillMapper;
    @Mock private WalletSecondTransRecordMapper baseMapper;
    @Mock private WalletSecondTransRecordDetailMapper walletSecondTransRecordDetailMapper;
    @Mock private CustomerReserveAcctService customerReserveAcctService;
    @Mock private ReserveAcctCalculateService reserveAcctCalculateService;
    @Spy @InjectMocks private WalletSecondTransRecordServiceImpl target;

    private AutoCloseable mocks;
    private WalletSecondTransRecordService service;

    /**
     * 初始化 MyBatis 列缓存和暴露当前代理的本地服务，避免连接数据库及外部平台。
     */
    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(target, "baseMapper", baseMapper);
        for (Class<?> entity : List.of(CustomerReserveAcctTranDetail.class, CustomerBill.class,
                AgentReserveAcct.class, AgentReserveAcctTranDetail.class, WalletSecondTransRecordDetail.class)) {
            TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), entity);
        }
        ProxyFactory factory = new ProxyFactory(target);
        factory.setExposeProxy(true);
        service = (WalletSecondTransRecordService) factory.getProxy();
        doReturn("record-1").when(target).saveRecords(anyInt(), any(), any(), any());
        doReturn(BigDecimal.ZERO).when(target).getRemainAmount(anyString());
        doReturn("customer-flow").when(target).changeReserveAcct(anyString(), any(), anyInt(), any(), anyBoolean(), anyString());
    }

    /**
     * 释放 Mockito 资源。
     *
     * @throws Exception 资源关闭失败
     */
    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    /**
     * 验证充值扣款和退款加款均同时触发客户与代理商变更。
     *
     * @param type 充值或退款类型
     */
    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void changesBothAccountsWhenEnabled(int type) {
        AgentReserveAcct account = new AgentReserveAcct();
        account.setId("agent-reserve");
        when(agentReserveAcctMapper.selectOne(any())).thenReturn(account);
        useActualCustomerChange(type);

        service.executeSaveRecord(record(type), request(type, 1));

        verify(target).changeReserveAcct(eq("customer-reserve"), any(), eq(type), any(), eq(true), eq("customer"));
        if (type == 1) {
            verify(customerReserveAcctService).updateReduceTotalAmount(eq("customer-reserve"), eq(new BigDecimal("95.00")),
                    anyString(), eq(ReserveTranType.ADV_RECHARGE.getCode()), eq(true));
            verify(agentReserveAcctCalculateService).reduceTotalAmount(eq("agent-reserve"), eq(new BigDecimal("95.00")),
                    eq("ws_record-1"), eq(ReserveTranType.ADV_RECHARGE.getCode()),
                    eq(GlobalConstant.PLATFORM_OCEAN_ID));
            verify(agentReserveAcctCalculateService, never()).incrTotalAmount(anyString(), any(), anyString(), anyString(), anyString());
        } else {
            verify(customerReserveAcctService).updateIncrTotalAmount(eq("customer-reserve"), eq(new BigDecimal("95.00")),
                    anyString(), eq(ReserveTranType.REFUND_RESERVE.getCode()));
            verify(agentReserveAcctCalculateService).incrTotalAmount(eq("agent-reserve"), eq(new BigDecimal("95.00")),
                    eq("ws_record-1"), eq(ReserveTranType.REFUND_RESERVE.getCode()),
                    eq(GlobalConstant.PLATFORM_OCEAN_ID));
            verify(agentReserveAcctCalculateService, never()).reduceTotalAmount(anyString(), any(), anyString(), anyString(), anyString());
        }
    }

    /**
     * 客户修改充值返点后，两方均按新的客户实付扣款。
     */
    @Test
    void usesCustomCustomerRebateForBothAccounts() {
        AgentReserveAcct account = new AgentReserveAcct();
        account.setId("agent-reserve");
        when(agentReserveAcctMapper.selectOne(any())).thenReturn(account);
        useActualCustomerChange(1);
        QueryTxWalletTransReqVo param = request(1, 1);
        param.setRebatePoint("10");

        service.executeSaveRecord(record(1), param);

        verify(customerReserveAcctService).updateReduceTotalAmount(eq("customer-reserve"), eq(new BigDecimal("90.00")),
                anyString(), anyString(), eq(true));
        verify(agentReserveAcctCalculateService).reduceTotalAmount(eq("agent-reserve"), eq(new BigDecimal("90.00")),
                anyString(), anyString(), eq(GlobalConstant.PLATFORM_OCEAN_ID));
    }

    /**
     * 多条不同返点的退款明细按实付合计退回两方备款。
     */
    @Test
    void refundsSumOfDetailPaymentsToBothAccounts() {
        AgentReserveAcct account = new AgentReserveAcct();
        account.setId("agent-reserve");
        when(agentReserveAcctMapper.selectOne(any())).thenReturn(account);
        useActualCustomerChange(2);
        EnterOrderTransferRecordRespVo record = record(2);
        EnterOrderTransactionDetailsRespVo first = record.getChildren().get(0);
        first.setTransactionAmount("40.00");
        first.getPointInfoList().get(0).setPaymentAmount("38.00");
        EnterOrderTransactionDetailsRespVo second = record(2).getChildren().get(0);
        second.setTransactionAmount("60.00");
        second.getPointInfoList().get(0).setRebatePoint("10");
        second.getPointInfoList().get(0).setPaymentAmount("54.00");
        record.getChildren().add(second);

        service.executeSaveRecord(record, request(2, 1));

        verify(customerReserveAcctService).updateIncrTotalAmount(eq("customer-reserve"), eq(new BigDecimal("92.00")),
                anyString(), anyString());
        verify(agentReserveAcctCalculateService).incrTotalAmount(eq("agent-reserve"), eq(new BigDecimal("92.00")),
                anyString(), anyString(), eq(GlobalConstant.PLATFORM_OCEAN_ID));
    }

    /**
     * 验证不扣除、不退回时，两边都不操作备款。
     *
     * @param type 充值或退款类型
     */
    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void changesNeitherAccountWhenDisabled(int type) {
        service.executeSaveRecord(record(type), request(type, 0));
        verify(target, never()).changeReserveAcct(anyString(), any(), anyInt(), any(), anyBoolean(), anyString());
        verifyNoInteractions(agentReserveAcctMapper, agentReserveAcctCalculateService, agentReserveAcctTranDetailMapper);
    }

    /**
     * 19 位订单编号生成的充值、退款流水均满足数据库 tran_no 的 30 位上限。
     *
     * @param type 充值或退款类型
     */
    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void transactionNumberFitsExistingColumn(int type) {
        String recordId = Long.toString(Long.MAX_VALUE);
        doReturn(recordId).when(target).saveRecords(anyInt(), any(), any(), any());
        AgentReserveAcct account = new AgentReserveAcct();
        account.setId("agent-reserve");
        when(agentReserveAcctMapper.selectOne(any())).thenReturn(account);

        service.executeSaveRecord(record(type), request(type, 1));

        ArgumentCaptor<String> tranNo = ArgumentCaptor.forClass(String.class);
        if (type == 1) {
            verify(agentReserveAcctCalculateService).reduceTotalAmount(anyString(), any(), tranNo.capture(), anyString(), anyString());
        } else {
            verify(agentReserveAcctCalculateService).incrTotalAmount(anyString(), any(), tranNo.capture(), anyString(), anyString());
        }
        assertTrue(tranNo.getValue().length() <= 30, "代理商流水编号必须适配现有 varchar(30)");
        assertTrue(tranNo.getValue().endsWith(recordId), "流水编号应保留完整订单编号");
    }

    /**
     * 未配置代理商备款账户时，沿用普通交易的跳过规则。
     */
    @Test
    void skipsUnconfiguredAgentAccount() {
        service.executeSaveRecord(record(1), request(1, 1));
        verify(agentReserveAcctMapper).selectOne(any());
        verifyNoInteractions(agentReserveAcctCalculateService);
    }

    /**
     * 客户资金变更失败时，不继续修改代理商余额。
     */
    @Test
    void doesNotChangeAgentWhenCustomerChangeFails() {
        doThrow(new IllegalStateException("余额不足")).when(target)
                .changeReserveAcct(anyString(), any(), anyInt(), any(), anyBoolean(), anyString());
        assertThrows(IllegalStateException.class, () -> service.executeSaveRecord(record(1), request(1, 1)));
        verifyNoInteractions(agentReserveAcctMapper, agentReserveAcctCalculateService);
    }

    /**
     * 删除订单时，代理商按自己的原流水金额冲回，历史订单没有流水时不变更。
     *
     * @param sign 原代理商流水的方向，零表示没有原流水
     */
    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1})
    void reversesOnlyExistingAgentFlow(int sign) {
        String recordId = Long.toString(Long.MAX_VALUE);
        WalletSecondTransRecord record = new WalletSecondTransRecord();
        record.setId(Long.MAX_VALUE);
        record.setTranType(2);
        record.setChangeReserve(1);
        record.setCustomerReserveId("customer-reserve");
        when(baseMapper.selectById(recordId)).thenReturn(record);
        CustomerReserveAcctTranDetail customerFlow = new CustomerReserveAcctTranDetail();
        customerFlow.setTranAmount(new BigDecimal("95.00"));
        when(customerReserveAcctTranDetailMapper.selectOne(any())).thenReturn(customerFlow);
        CustomerReserveAcct customer = new CustomerReserveAcct();
        customer.setId("customer-reserve");
        customer.setCustId("customer");
        when(customerReserveAcctService.getById("customer-reserve")).thenReturn(customer);
        GetReserveAmoutRespVo available = new GetReserveAmoutRespVo();
        available.setAvailableAmout(new BigDecimal("1000"));
        available.setIsAvailableAdvances(true);
        when(reserveAcctCalculateService.getActualEffectiveAmount("customer-reserve")).thenReturn(available);
        if (sign != 0) {
            AgentReserveAcctTranDetail agentFlow = new AgentReserveAcctTranDetail();
            agentFlow.setReserveFundId("original-agent-reserve");
            agentFlow.setTranAmount(new BigDecimal("92.00").multiply(BigDecimal.valueOf(sign)));
            when(agentReserveAcctTranDetailMapper.selectOne(any())).thenReturn(agentFlow);
        }
        doReturn(true).when(target).deleteByRecordId(recordId);

        service.removeSupplementOrder(recordId);

        ArgumentCaptor<String> tranNo = ArgumentCaptor.forClass(String.class);
        if (sign > 0) {
            verify(agentReserveAcctCalculateService).reduceTotalAmount(eq("original-agent-reserve"), eq(new BigDecimal("92.00")),
                    tranNo.capture(), eq(ReserveTranType.REMOVE_ORDER.getCode()), eq(GlobalConstant.PLATFORM_OCEAN_ID));
        } else if (sign < 0) {
            verify(agentReserveAcctCalculateService).incrTotalAmount(eq("original-agent-reserve"), eq(new BigDecimal("92.00")),
                    tranNo.capture(), eq(ReserveTranType.REMOVE_ORDER.getCode()), eq(GlobalConstant.PLATFORM_OCEAN_ID));
        } else {
            verifyNoInteractions(agentReserveAcctCalculateService);
        }
        if (sign != 0) {
            assertTrue(tranNo.getValue().length() <= 30, "删除冲回流水编号必须适配现有 varchar(30)");
            assertTrue(tranNo.getValue().endsWith(recordId), "删除冲回流水编号应保留完整订单编号");
        }
    }

    /**
     * 构造可提交的交易明细，使用非零返点覆盖交易金额与实付不相同的场景。
     *
     * @param type 充值或退款类型
     * @return 包含客户资金账户和返点信息的订单
     */
    private EnterOrderTransferRecordRespVo record(int type) {
        TransactionDetailsPointReqVo point = new TransactionDetailsPointReqVo();
        point.setFundAccountId("customer-reserve");
        point.setRebateTypeName("返点-现金点");
        point.setRebatePoint("5");
        point.setPaymentAmount("95.00");
        EnterOrderTransactionDetailsRespVo detail = new EnterOrderTransactionDetailsRespVo();
        detail.setType(TransferTypeEnum.getByType(type).getName());
        detail.setAccountId("123");
        detail.setTransactionAmount("100.00");
        detail.setPointInfoList(new ArrayList<>(List.of(point)));
        EnterOrderTransferRecordRespVo record = new EnterOrderTransferRecordRespVo();
        record.setAmount("100.00");
        record.setCustId("customer");
        record.setCustName("测试客户");
        record.setAgentId(22L);
        record.setTransferStatus(OceanTransferStatusEnum.TRANSFER_SUCCESS.getName());
        record.setChildren(new ArrayList<>(List.of(detail)));
        return record;
    }

    /**
     * 构造资金变更开关参数。
     *
     * @param type    充值或退款类型
     * @param enabled 是否变更资金
     * @return 补录提交参数
     */
    private QueryTxWalletTransReqVo request(int type, int enabled) {
        QueryTxWalletTransReqVo param = new QueryTxWalletTransReqVo();
        param.setTransferType(type);
        param.setChangeFundAccount(enabled);
        return param;
    }

    /**
     * 使用实际客户资金变更方法，校验代理商金额与客户实际传入资金服务的金额相同。
     *
     * @param type 充值或退款类型
     */
    private void useActualCustomerChange(int type) {
        doCallRealMethod().when(target).changeReserveAcct(anyString(), any(), anyInt(), any(), anyBoolean(), anyString());
        if (type == 1) {
            GetReserveAmoutRespVo available = new GetReserveAmoutRespVo();
            available.setAvailableAmout(new BigDecimal("1000"));
            when(reserveAcctCalculateService.getActualEffectiveAmount("customer-reserve")).thenReturn(available);
        }
    }
}
