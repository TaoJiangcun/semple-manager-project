package com.semple.manager.base.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.bean.ocean.AgentReserveAcct;
import com.semple.manager.base.bean.ocean.CustomerGroupInfo;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.bean.ocean.RecipientInfoSecondary;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.AgentGroupInfoService;
import com.semple.manager.base.service.ocean.AgentReserveAcctCalculateService;
import com.semple.manager.base.service.ocean.CustomerGroupInfoService;
import com.semple.manager.base.service.ocean.CustomerPayRecordSecondaryService;
import com.semple.manager.base.service.ocean.impl.CustomerPayRecordSecondaryServiceImpl;
import com.semple.manager.base.service.ocean.impl.ReserveAcctCalculateServiceImpl;
import com.semple.manager.base.utils.WechatMsgTemplateUtil;
import com.semple.manager.base.vo.resp.GetAgentGroupInfoRespVo;
import com.semple.manager.feign.out.FeishuApprovalFeignService;
import com.semple.manager.feign.out.WechatFeignService;
import com.semple.manager.utils.util.Result;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.*;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 使用真实事务和行锁验证二代补录回调，资金计算与外部推送使用本地替身。
 *
 * @author  huyao
 * @date    2026/10/28
 */
class CustomerPayRecordSecondaryNoticeTest {

    @Mock private RecipientInfoSecondaryMapper recipientInfoSecondaryMapper;
    @Mock private CustomerReserveAcctMapper customerReserveAcctMapper;
    @Mock private CustomerInfoMapper customerInfoMapper;
    @Mock private AgentInfoMapper agentInfoMapper;
    @Mock private SysUserMapper sysUserMapper;
    @Mock private SysDeptMapper sysDeptMapper;
    @Mock private ReserveAcctCalculateServiceImpl reserveAcctCalculateService;
    @Mock private RedisUtils redisUtils;
    @Mock private AgentReserveAcctMapper agentReserveAcctMapper;
    @Mock private ApprovalTemplateMapper approvalTemplateMapper;
    @Mock private FeishuApprovalFeignService feishuApprovalFeignService;
    @Mock private AgentReserveAcctCalculateService agentReserveAcctCalculateService;
    @Mock private CustomerGroupInfoService customerGroupInfoService;
    @Mock private AgentGroupInfoService agentGroupInfoService;
    @Mock private WechatFeignService wechatFeignService;
    @Spy private WechatMsgTemplateUtil wechatMsgTemplateUtil = new WechatMsgTemplateUtil();
    @InjectMocks private CustomerPayRecordSecondaryServiceImpl target;

    private AutoCloseable mocks;
    private JdbcTemplate jdbc;
    private DataSourceTransactionManager transactionManager;
    private CustomerPayRecordSecondaryMapper mapper;
    private CustomerPayRecordSecondaryMapper actualMapper;
    private CustomerPayRecordSecondaryService service;

    /**
     * 为每个用例创建独立数据库，并通过 Spring 代理运行实际事务边界。
     *
     * @throws Exception 初始化 MyBatis 或 Mockito 失败
     */
    @BeforeEach
    void setUp() throws Exception {
        mocks = MockitoAnnotations.openMocks(this);
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=5000");
        jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("CREATE TABLE customer_pay_record_secondary (id BIGINT PRIMARY KEY, corporate_id BIGINT, "
                + "pay_attribute INT, agent_id BIGINT, cust_id VARCHAR(64), recipient_id BIGINT, "
                + "pay_acct_name VARCHAR(128), pay_acct_no VARCHAR(64), pay_amount DECIMAL(18,2), "
                + "reserve_fund_id VARCHAR(64), received_time TIMESTAMP, approval_status INT, "
                + "pay_screenshot VARCHAR(1024), approval_code VARCHAR(128) UNIQUE, approval_status_code VARCHAR(64), "
                + "approval_time TIMESTAMP, deleted INT, create_by VARCHAR(64), create_time TIMESTAMP, "
                + "update_by VARCHAR(64), update_time TIMESTAMP)");
        jdbc.execute("CREATE TABLE test_balance (id VARCHAR(64) PRIMARY KEY, amount DECIMAL(18,2))");
        jdbc.execute("CREATE TABLE test_ledger (account_id VARCHAR(64), amount DECIMAL(18,2))");
        jdbc.update("INSERT INTO test_balance VALUES ('customer', 1000), ('agent', 2000)");
        jdbc.update("INSERT INTO customer_pay_record_secondary "
                + "(id, corporate_id, pay_attribute, agent_id, cust_id, recipient_id, pay_acct_name, pay_acct_no, "
                + "pay_amount, reserve_fund_id, received_time, approval_code, approval_status_code, deleted) "
                + "VALUES (1, 10, 1, 20, 'cust', 30, '测试打款账户', '123456', 100.25, 'customer', "
                + "TIMESTAMP '2026-10-27 12:00:00', 'approval', 'PENDING_APPROVAL', 1)");

        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setDbConfig(new GlobalConfig.DbConfig().setLogicNotDeleteValue("1").setLogicDeleteValue("0"));
        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(dataSource);
        factory.setConfiguration(configuration);
        factory.setGlobalConfig(globalConfig);
        var sqlSessionFactory = factory.getObject();
        sqlSessionFactory.getConfiguration().addMapper(CustomerPayRecordSecondaryMapper.class);
        actualMapper = new SqlSessionTemplate(sqlSessionFactory)
                .getMapper(CustomerPayRecordSecondaryMapper.class);
        mapper = mock(CustomerPayRecordSecondaryMapper.class, AdditionalAnswers.delegatesTo(actualMapper));
        ReflectionTestUtils.setField(target, "baseMapper", mapper);
        ReflectionTestUtils.setField(wechatMsgTemplateUtil, "wechatFeignService", wechatFeignService);
        transactionManager = new DataSourceTransactionManager(dataSource);
        ProxyFactory proxyFactory = new ProxyFactory(target);
        proxyFactory.addAdvice(new TransactionInterceptor(transactionManager, new AnnotationTransactionAttributeSource()));
        service = (CustomerPayRecordSecondaryService) proxyFactory.getProxy();

        AgentReserveAcct agent = new AgentReserveAcct();
        agent.setId("agent");
        when(agentReserveAcctMapper.selectOne(any())).thenReturn(agent);
        RecipientInfoSecondary recipient = new RecipientInfoSecondary();
        recipient.setReceiptName("测试收款账户");
        recipient.setBankNo("654321");
        when(recipientInfoSecondaryMapper.selectById(any())).thenReturn(recipient);
        when(customerGroupInfoService.getCustGroup("cust", "WECHAT_MESSAGE"))
                .thenReturn(List.of(customerGroup("customer-group")));
        when(agentGroupInfoService.getAgentGroupInfo(20L, "WECHAT_MESSAGE"))
                .thenReturn(List.of(agentGroup("agent-group")));
        when(wechatFeignService.sendWxMessage(any())).thenReturn(Result.success(true));
        when(wechatFeignService.sendTextMsg(any())).thenReturn(Result.success(true));
        when(reserveAcctCalculateService.incrTotalAmount(anyString(), any(), anyString(), anyString()))
                .thenAnswer(invocation -> {
                    CustomerReserveAcct account = new CustomerReserveAcct();
                    account.setReserveAmount(credit(invocation.getArgument(0), invocation.getArgument(1)));
                    return account;
                });
        when(agentReserveAcctCalculateService.incrTotalAmount(anyString(), any(), anyString(), anyString(), isNull()))
                .thenAnswer(invocation -> {
                    AgentReserveAcct account = new AgentReserveAcct();
                    account.setReserveAmount(credit(invocation.getArgument(0), invocation.getArgument(1)));
                    return account;
                });
    }

    /**
     * 关闭测试数据库及 Mockito 资源。
     *
     * @throws Exception 资源释放失败
     */
    @AfterEach
    void tearDown() throws Exception {
        if (jdbc != null) {
            jdbc.execute("SHUTDOWN");
        }
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * 外层事务提交之前不推送，提交之后使用入账后的余额推送。
     */
    @Test
    void sendsOnlyAfterOuterTransactionCommits() {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
            verifyNoInteractions(wechatFeignService);
            assertEquals("APPROVED_APPROVAL", status());
        });
        assertMoney("1100.25", "2100.25", 2);
        verify(wechatFeignService).sendWxMessage(argThat(message ->
                message.getConversationId().equals("customer-group")
                        && message.getTextContent().contains("资金账户余额变更为：1100.25")
                        && message.getTextContent().contains("打款日期：2026-10-27")));
        verify(wechatFeignService).sendTextMsg(argThat(message ->
                message.getConversationId().equals("agent-group")
                        && message.getTextContent().contains("端口剩余备款：2100.25")
                        && !message.getTextContent().contains("1100.25")));
    }

    /**
     * 外层回滚会撤销状态、两边入账及流水，且不发送通知。
     */
    @Test
    void outerRollbackDoesNotSendOrKeepMoney() {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            service.updateApprovalStatus("approval", "APPROVED_APPROVAL");
            status.setRollbackOnly();
        });
        assertMoney("1000.00", "2000.00", 0);
        assertEquals("PENDING_APPROVAL", status());
        verifyNoInteractions(wechatFeignService);
    }

    /**
     * 任一资金操作失败时整个审批回滚。
     */
    @Test
    void agentFailureRollsBackCustomerCredit() {
        doThrow(new IllegalStateException("模拟代理商资金更新失败")).when(agentReserveAcctCalculateService)
                .incrTotalAmount(anyString(), any(), anyString(), anyString(), isNull());
        assertThrows(IllegalStateException.class, () -> service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        assertMoney("1000.00", "2000.00", 0);
        assertEquals("PENDING_APPROVAL", status());
        verifyNoInteractions(wechatFeignService);
    }

    /**
     * 状态更新失败既不能留下入账，也不能提前推送成功通知。
     *
     * @param throwsException 是否模拟数据库抛出异常
     */
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void statusUpdateFailureRollsBackAndDoesNotSend(boolean throwsException) {
        if (throwsException) {
            doThrow(new IllegalStateException("模拟状态更新失败")).when(mapper).update(any());
        } else {
            doReturn(0).when(mapper).update(any());
        }
        assertThrows(RuntimeException.class, () -> service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        assertMoney("1000.00", "2000.00", 0);
        assertEquals("PENDING_APPROVAL", status());
        verifyNoInteractions(wechatFeignService);
    }

    /**
     * 顺序重复回调只入账和推送一次。
     */
    @Test
    void repeatedCallbackIsIdempotent() {
        assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        assertMoney("1100.25", "2100.25", 2);
        verify(wechatFeignService, times(1)).sendWxMessage(any());
        verify(wechatFeignService, times(1)).sendTextMsg(any());
    }

    /**
     * 两个独立事务同时处理同一审批时，真实行锁阻止重复入账及推送。
     *
     * @throws Exception 并发任务失败或等待超时
     */
    @Test
    void concurrentCallbacksCreditAndSendOnce() throws Exception {
        CountDownLatch firstHasLock = new CountDownLatch(1);
        CountDownLatch secondRequestsLock = new CountDownLatch(1);
        CountDownLatch releaseFirst = new CountDownLatch(1);
        // 保留真实 Mapper 查询，仅在第二个请求开始执行锁查询时通知第一个请求。
        doAnswer(invocation -> {
            if (Thread.currentThread().getName().equals("second-callback")) {
                secondRequestsLock.countDown();
            }
            return actualMapper.selectByApprovalCodeForUpdate(invocation.getArgument(0));
        }).when(mapper).selectByApprovalCodeForUpdate("approval");
        doAnswer(invocation -> {
            firstHasLock.countDown();
            assertTrue(releaseFirst.await(10, TimeUnit.SECONDS));
            CustomerReserveAcct account = new CustomerReserveAcct();
            account.setReserveAmount(credit("customer", invocation.getArgument(1)));
            return account;
        }).when(reserveAcctCalculateService).incrTotalAmount(anyString(), any(), anyString(), anyString());
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> first = executor.submit(() -> service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
            assertTrue(firstHasLock.await(5, TimeUnit.SECONDS));
            Future<Boolean> second = executor.submit(() -> {
                Thread.currentThread().setName("second-callback");
                return service.updateApprovalStatus("approval", "APPROVED_APPROVAL");
            });
            assertTrue(secondRequestsLock.await(5, TimeUnit.SECONDS));
            await().atMost(Duration.ofSeconds(5)).until(() -> jdbc.queryForObject(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.SESSIONS WHERE SESSION_STATE='BLOCKED'", Integer.class) > 0);
            assertFalse(second.isDone());
            releaseFirst.countDown();
            assertTrue(first.get(10, TimeUnit.SECONDS));
            assertTrue(second.get(10, TimeUnit.SECONDS));
        } finally {
            releaseFirst.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
        assertMoney("1100.25", "2100.25", 2);
        verify(wechatFeignService, times(1)).sendWxMessage(any());
        verify(wechatFeignService, times(1)).sendTextMsg(any());
    }

    /**
     * 非通过状态不入账也不推送，只有拒绝及撤回会更新为结束状态。
     *
     * @param callbackStatus 待测试的飞书状态编码
     */
    @ParameterizedTest
    @ValueSource(strings = {"PENDING_APPROVAL", "REJECTED_APPROVAL", "CANCELED_APPROVAL", "REVERTED_APPROVAL"})
    void nonApprovedStatusesDoNotCreditOrSend(String callbackStatus) {
        assertTrue(service.updateApprovalStatus("approval", callbackStatus));
        assertMoney("1000.00", "2000.00", 0);
        String expected = callbackStatus.equals("REJECTED_APPROVAL") || callbackStatus.equals("CANCELED_APPROVAL")
                ? callbackStatus : "PENDING_APPROVAL";
        assertEquals(expected, status());
        verifyNoInteractions(wechatFeignService);
    }

    /**
     * 已拒绝的审批不能被迟到的通过事件再次入账。
     */
    @Test
    void lateApprovalDoesNotReopenRejectedRecord() {
        service.updateApprovalStatus("approval", "REJECTED_APPROVAL");
        assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        assertEquals("REJECTED_APPROVAL", status());
        assertMoney("1000.00", "2000.00", 0);
        verifyNoInteractions(wechatFeignService);
    }

    /**
     * 所有绑定群均独立发送，同群去重且跳过无群编号的脏数据。
     * 第一个群返回失败也不能阻断后续群或使审批失败。
     *
     * @param customerPay 是否测试客户打款
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void sendsAllDistinctGroupsAndContinuesAfterFailure(boolean customerPay) {
        if (customerPay) {
            when(customerGroupInfoService.getCustGroup("cust", "WECHAT_MESSAGE"))
                    .thenReturn(Arrays.asList(customerGroup("first"), customerGroup("second"),
                            customerGroup("second"), customerGroup(""), null));
            when(wechatFeignService.sendWxMessage(any())).thenReturn(Result.success(false), Result.success(true));
        } else {
            useCompanyPay();
            when(agentGroupInfoService.getAgentGroupInfo(20L, "WECHAT_MESSAGE"))
                    .thenReturn(Arrays.asList(agentGroup("first"), agentGroup("second"),
                            agentGroup("second"), agentGroup(""), null));
            when(wechatFeignService.sendTextMsg(any())).thenReturn(Result.error("模拟发送失败"), Result.success(true));
        }
        assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        assertEquals("APPROVED_APPROVAL", status());
        if (customerPay) {
            assertMoney("1100.25", "2100.25", 2);
            verify(wechatFeignService, times(2)).sendWxMessage(any());
            verify(wechatFeignService).sendWxMessage(argThat(message -> message.getConversationId().equals("second")));
            verify(wechatFeignService).sendTextMsg(argThat(message -> message.getConversationId().equals("agent-group")));
        } else {
            assertMoney("1000.00", "2100.25", 1);
            verify(wechatFeignService, times(2)).sendTextMsg(any());
            verify(wechatFeignService).sendTextMsg(argThat(message -> message.getConversationId().equals("second")
                    && message.getTextContent().contains("端口剩余备款：2100.25")));
            verify(wechatFeignService, never()).sendWxMessage(any());
        }
    }

    /**
     * 推送接口抛异常后继续处理其他群，已提交的资金不受影响。
     */
    @Test
    void thrownSendFailureDoesNotStopOtherGroups() {
        when(customerGroupInfoService.getCustGroup("cust", "WECHAT_MESSAGE"))
                .thenReturn(List.of(customerGroup("first"), customerGroup("second")));
        when(wechatFeignService.sendWxMessage(any())).thenThrow(new IllegalStateException("模拟超时"))
                .thenReturn(Result.success(true));
        assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        assertMoney("1100.25", "2100.25", 2);
        verify(wechatFeignService, times(2)).sendWxMessage(any());
        verify(wechatFeignService).sendTextMsg(any());
    }

    /**
     * 一方没有绑定群时，正常入账且不影响另一方的通知。
     *
     * @param customerPay 是否测试客户打款
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void noBoundGroupStillCommits(boolean customerPay) {
        if (customerPay) {
            when(customerGroupInfoService.getCustGroup("cust", "WECHAT_MESSAGE")).thenReturn(List.of());
        } else {
            useCompanyPay();
            when(agentGroupInfoService.getAgentGroupInfo(20L, "WECHAT_MESSAGE")).thenReturn(List.of());
        }
        assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        assertMoney(customerPay ? "1100.25" : "1000.00", "2100.25", customerPay ? 2 : 1);
        if (customerPay) {
            verify(wechatFeignService, never()).sendWxMessage(any());
            verify(wechatFeignService).sendTextMsg(argThat(message -> message.getConversationId().equals("agent-group")));
        } else {
            verifyNoInteractions(wechatFeignService);
        }
    }

    /**
     * 查询绑定信息失败不会把已提交的入账响应变成失败。
     */
    @Test
    void groupLookupFailureDoesNotFailCommittedApproval() {
        when(customerGroupInfoService.getCustGroup("cust", "WECHAT_MESSAGE"))
                .thenThrow(new IllegalStateException("模拟群配置查询异常"));
        assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        assertMoney("1100.25", "2100.25", 2);
        assertEquals("APPROVED_APPROVAL", status());
        verify(wechatFeignService, never()).sendWxMessage(any());
        verify(wechatFeignService).sendTextMsg(argThat(message -> message.getConversationId().equals("agent-group")));
    }

    /**
     * 客户打款也通知代理商的全部有效绑定群，单群失败后继续发送并按群去重。
     */
    @Test
    void customerPayNotifiesAllAgentGroupsAfterAgentSendFailure() {
        when(agentGroupInfoService.getAgentGroupInfo(20L, "WECHAT_MESSAGE"))
                .thenReturn(Arrays.asList(agentGroup("first-agent"), agentGroup("second-agent"),
                        agentGroup("second-agent"), agentGroup(""), null));
        when(wechatFeignService.sendTextMsg(any())).thenReturn(Result.success(false), Result.success(true));
        assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        assertMoney("1100.25", "2100.25", 2);
        verify(wechatFeignService).sendWxMessage(argThat(message -> message.getConversationId().equals("customer-group")));
        verify(wechatFeignService, times(2)).sendTextMsg(any());
        verify(wechatFeignService).sendTextMsg(argThat(message -> message.getConversationId().equals("second-agent")
                && message.getTextContent().contains("端口剩余备款：2100.25")));
    }

    /**
     * 客户打款没有代理商群时，客户群仍正常收到客户余额通知。
     */
    @Test
    void customerPayWithoutAgentGroupStillNotifiesCustomer() {
        when(agentGroupInfoService.getAgentGroupInfo(20L, "WECHAT_MESSAGE")).thenReturn(List.of());
        assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        verify(wechatFeignService).sendWxMessage(argThat(message -> message.getConversationId().equals("customer-group")));
        verify(wechatFeignService, never()).sendTextMsg(any());
        assertMoney("1100.25", "2100.25", 2);
    }

    /**
     * 代理商群查询失败不影响已发送的客户群通知或已提交的资金。
     */
    @Test
    void agentGroupLookupFailureKeepsCustomerNoticeAndMoney() {
        when(agentGroupInfoService.getAgentGroupInfo(20L, "WECHAT_MESSAGE"))
                .thenThrow(new IllegalStateException("模拟代理商群查询异常"));
        assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        verify(wechatFeignService).sendWxMessage(any());
        verify(wechatFeignService, never()).sendTextMsg(any());
        assertMoney("1100.25", "2100.25", 2);
    }

    /**
     * 客户和代理商均未绑定群时只完成入账，不发送通知。
     */
    @Test
    void bothSidesWithoutGroupsStillCommitCustomerPay() {
        when(customerGroupInfoService.getCustGroup("cust", "WECHAT_MESSAGE")).thenReturn(List.of());
        when(agentGroupInfoService.getAgentGroupInfo(20L, "WECHAT_MESSAGE")).thenReturn(List.of());
        assertTrue(service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        verifyNoInteractions(wechatFeignService);
        assertMoney("1100.25", "2100.25", 2);
    }

    /**
     * 删除或不存在的记录不可入账，未知状态也应拒绝。
     */
    @Test
    void deletedRecordAndUnknownStatusAreRejected() {
        assertThrows(BaseServiceException.class, () -> service.updateApprovalStatus("approval", "UNKNOWN"));
        jdbc.update("UPDATE customer_pay_record_secondary SET deleted=0 WHERE id=1");
        assertThrows(BaseServiceException.class, () -> service.updateApprovalStatus("approval", "APPROVED_APPROVAL"));
        assertMoney("1000.00", "2000.00", 0);
        verifyNoInteractions(wechatFeignService);
    }

    /**
     * 切换为仅操作代理商资金账户的我司打款场景。
     */
    private void useCompanyPay() {
        jdbc.update("UPDATE customer_pay_record_secondary SET pay_attribute=2, reserve_fund_id='agent' WHERE id=1");
    }

    /**
     * 以实际数据库写入模拟资金服务，参与审批的同一事务。
     *
     * @param accountId 资金账户编号
     * @param amount    本次入账金额
     * @return 入账后的余额
     */
    private BigDecimal credit(String accountId, BigDecimal amount) {
        jdbc.update("UPDATE test_balance SET amount=amount+? WHERE id=?", amount, accountId);
        jdbc.update("INSERT INTO test_ledger VALUES (?, ?)", accountId, amount);
        return jdbc.queryForObject("SELECT amount FROM test_balance WHERE id=?", BigDecimal.class, accountId);
    }

    /**
     * 校验两个账户的余额和流水总数。
     *
     * @param customerAmount 客户余额
     * @param agentAmount    代理商余额
     * @param ledgerCount    流水条数
     */
    private void assertMoney(String customerAmount, String agentAmount, int ledgerCount) {
        assertEquals(new BigDecimal(customerAmount), jdbc.queryForObject(
                "SELECT amount FROM test_balance WHERE id='customer'", BigDecimal.class));
        assertEquals(new BigDecimal(agentAmount), jdbc.queryForObject(
                "SELECT amount FROM test_balance WHERE id='agent'", BigDecimal.class));
        assertEquals(ledgerCount, jdbc.queryForObject("SELECT COUNT(*) FROM test_ledger", Integer.class));
    }

    /**
     * 查询实际持久化的审批状态。
     *
     * @return 当前审批状态编码
     */
    private String status() {
        return jdbc.queryForObject("SELECT approval_status_code FROM customer_pay_record_secondary WHERE id=1", String.class);
    }

    /**
     * 构建客户测试群绑定。
     *
     * @param groupId 群编号
     * @return 含机器人配置的客户群
     */
    private CustomerGroupInfo customerGroup(String groupId) {
        CustomerGroupInfo group = new CustomerGroupInfo();
        group.setGroupId(groupId);
        group.setGuid("customer-guid");
        group.setWechatUserId("customer-bot");
        return group;
    }

    /**
     * 构建代理商测试群绑定。
     *
     * @param groupId 群编号
     * @return 含机器人配置的代理商群
     */
    private GetAgentGroupInfoRespVo agentGroup(String groupId) {
        GetAgentGroupInfoRespVo group = new GetAgentGroupInfoRespVo();
        group.setGroupId(groupId);
        group.setGuid("agent-guid");
        group.setIp("127.0.0.1");
        return group;
    }
}
