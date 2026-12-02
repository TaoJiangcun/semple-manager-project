package com.semple.manager.base.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.semple.common.redis.util.RedisUtils;
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.system.SysMenu;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.service.ocean.impl.RedYellowPenaltyServiceImpl;
import com.semple.manager.base.vo.req.AddRedYellowPenaltyReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.req.UpdateRedYellowPenaltyApprovalStatusReqVo;
import com.semple.manager.base.vo.resp.CorporateConfigRespVo;
import com.semple.manager.base.vo.resp.MessageGroupInfoRespVo;
import com.semple.manager.base.vo.resp.RedYellowPenaltyAccountDetailRespVo;
import com.semple.manager.base.vo.resp.RedYellowPenaltyAccountOptionRespVo;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 红黄牌扣罚的资金事务、并发访问及记录数据权限回归测试。
 *
 * @author  huyao
 * @date    2026/10/27
 */
class RedYellowPenaltyServiceTest {

    private final RedYellowPenaltyServiceImpl service = new RedYellowPenaltyServiceImpl();
    private final RedYellowPenaltyMapper records = mock(RedYellowPenaltyMapper.class);
    private final AccountPenaltyMapper penalties = mock(AccountPenaltyMapper.class);
    private final CustomerInfoMapper customers = mock(CustomerInfoMapper.class);
    private final CustomerReserveAcctMapper accounts = mock(CustomerReserveAcctMapper.class);
    private final SysUserMapper users = mock(SysUserMapper.class);
    private final CustomerBillMapper bills = mock(CustomerBillMapper.class);
    private final ReserveAcctCalculateService funds = mock(ReserveAcctCalculateService.class);
    private final RedissonClientTemplate locks = mock(RedissonClientTemplate.class);
    private final PlatformTransactionManager transactions = mock(PlatformTransactionManager.class);
    private final RedisUtils redis = mock(RedisUtils.class);
    private final FeiShuImFeignService messages = mock(FeiShuImFeignService.class);
    private final CorporateConfigService configs = mock(CorporateConfigService.class);
    private final MessageGroupInfoService groups = mock(MessageGroupInfoService.class);
    private final SysUserService userService = mock(SysUserService.class);
    private final SysRoleService roles = mock(SysRoleService.class);
    private final SysMenuService menus = mock(SysMenuService.class);
    private final SysDeptService departments = mock(SysDeptService.class);
    private final Map<String, ReentrantLock> mutexes = new ConcurrentHashMap<>();
    private final CustomerInfo customer = new CustomerInfo();
    private final CustomerReserveAcct account = new CustomerReserveAcct();
    private final RedYellowPenalty pending = new RedYellowPenalty();
    private final SysUser user = new SysUser();

    /**
     * 装配不连接数据库、Redis 或飞书的业务测试实例。
     */
    @BeforeEach
    void setUp() {
        Map<String, Object> dependencies = new HashMap<>();
        dependencies.put("baseMapper", records);
        dependencies.put("accountPenaltyMapper", penalties);
        dependencies.put("customerInfoMapper", customers);
        dependencies.put("customerReserveAcctMapper", accounts);
        dependencies.put("sysUserMapper", users);
        dependencies.put("customerBillMapper", bills);
        dependencies.put("reserveAcctCalculateService", funds);
        dependencies.put("redissonClientTemplate", locks);
        dependencies.put("transactionManager", transactions);
        dependencies.put("redisUtils", redis);
        dependencies.put("feiShuImFeignService", messages);
        dependencies.put("corporateConfigService", configs);
        dependencies.put("messageGroupInfoService", groups);
        dependencies.put("sysUserService", userService);
        dependencies.put("sysRoleService", roles);
        dependencies.put("sysMenuService", menus);
        dependencies.put("sysDeptService", departments);
        dependencies.forEach((name, dependency) -> ReflectionTestUtils.setField(service, name, dependency));
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), "test"), RedYellowPenalty.class);

        user.setId("user");
        user.setCorporateId(1L);
        user.setDeptId("dept");
        user.setUserName("申请人");
        user.setOpenUserId("open-user");
        customer.setId("customer");
        customer.setCorporateId(1L);
        customer.setResponsId("user");
        customer.setCustName("测试客户");
        account.setId("account");
        account.setCustId("customer");
        account.setDeleted(1);
        pending.setId(2L);
        pending.setCustId("customer");
        pending.setCustReserveAcctId("account");
        pending.setDeleted(1);
        pending.setApprovalStatus(1);
        pending.setPenaltyAmount(new BigDecimal("70.00"));
        pending.setCardType(1);
        pending.setCreateBy("user");

        AccountPenalty penalty = new AccountPenalty();
        penalty.setId(1L);
        penalty.setCustId("customer");
        penalty.setAdvertiserId(123456789L);
        penalty.setAdvertiserName("测试账户");
        penalty.setDeleted(1);
        when(penalties.selectById(1L)).thenReturn(penalty);
        when(customers.selectOne(any())).thenReturn(customer);
        when(accounts.selectOne(any())).thenReturn(account);
        when(accounts.selectByIdForUpdate("account")).thenReturn(account);
        when(users.selectOne(any())).thenReturn(user);
        when(userService.queryById("user")).thenReturn(user);
        SysMenu addScope = new SysMenu();
        addScope.setMenuId(11L);
        addScope.setPerms("accountPenalty:find:page");
        SysMenu approvalScope = new SysMenu();
        approvalScope.setMenuId(12L);
        approvalScope.setPerms("redYellowPenalty:find:page");
        when(menus.getUserDataScopeMenusFunction(null, "user", "dept")).thenReturn(List.of(addScope, approvalScope));
        when(menus.queryUserMaxDataScope(eq("user"), anyLong(), eq("dept"))).thenReturn(1);

        when(locks.tryLock(anyString(), eq(TimeUnit.SECONDS), anyLong(), anyLong())).thenAnswer(invocation ->
                mutexes.computeIfAbsent(invocation.getArgument(0), key -> new ReentrantLock()).tryLock());
        doAnswer(invocation -> {
            mutexes.get((String) invocation.getArgument(0)).unlock();
            return null;
        }).when(locks).unlock(anyString());
        when(transactions.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        when(records.selectById(2L)).thenReturn(pending);
        when(records.selectByIdForUpdate(2L)).thenReturn(pending);
        AtomicLong sequence = new AtomicLong(10);
        when(records.insert(any(RedYellowPenalty.class))).thenAnswer(invocation -> {
            invocation.<RedYellowPenalty>getArgument(0).setId(sequence.incrementAndGet());
            return 1;
        });
        when(records.update(isNull(), any(Wrapper.class))).thenReturn(1);
        when(bills.insert(any(CustomerBill.class))).thenReturn(1);
        GetReserveAmoutRespVo amount = new GetReserveAmoutRespVo();
        amount.setAvailableAmout(new BigDecimal("100.00"));
        when(funds.getActualEffectiveAmount("account")).thenReturn(amount);
        when(funds.toFrozen(anyString(), any(), anyString(), anyString(), eq(true))).thenReturn(1);
        when(funds.toThaw(anyString(), any(), anyString(), anyString())).thenReturn(1);
        when(funds.reduceTotalAmount(anyString(), any(), anyString(), anyString(), eq(true))).thenReturn(account);

        when(redis.get(anyString())).thenReturn("token");
        MessageGroupInfoRespVo group = new MessageGroupInfoRespVo();
        group.setGroupId("group");
        when(groups.queryMessageInfo(anyLong(), anyString())).thenReturn(group);
        CorporateConfigRespVo config = new CorporateConfigRespVo();
        config.setConfig("https://example.test");
        when(configs.findByCorporateIdAndCorporateConfigTypeName(anyLong(), anyString())).thenReturn(config);
    }

    /**
     * 确认成功及失败路径均释放当前线程持有的锁。
     */
    @AfterEach
    void assertLocksReleased() {
        assertTrue(mutexes.values().stream().noneMatch(ReentrantLock::isLocked));
    }

    /**
     * 验证先获取账户锁、提交资金事务，再释放锁及发送通知。
     */
    @Test
    void addCommitsBeforeUnlockAndNotification() {
        assertTrue(service.addRedYellowPenalty(1L, "user", addRequest()));
        InOrder order = inOrder(locks, transactions, accounts, funds, records, bills, messages);
        order.verify(locks).tryLock(eq(accountLockKey()), eq(TimeUnit.SECONDS), eq(0L), eq(-1L));
        order.verify(transactions).getTransaction(argThat(definition ->
                definition.getPropagationBehavior() == TransactionDefinition.PROPAGATION_REQUIRES_NEW
                        && definition.getIsolationLevel() == TransactionDefinition.ISOLATION_READ_COMMITTED));
        order.verify(accounts).selectByIdForUpdate("account");
        order.verify(funds).getActualEffectiveAmount("account");
        order.verify(records).insert(any(RedYellowPenalty.class));
        order.verify(funds).toFrozen(eq("account"), any(), anyString(), anyString(), eq(true));
        order.verify(bills).insert(any(CustomerBill.class));
        order.verify(transactions).commit(any());
        order.verify(locks).unlock(accountLockKey());
        order.verify(messages).sendInteractiveTextAndButtonMessage(anyLong(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), eq(true));
    }

    /**
     * 保存冻结账单失败时回滚业务事务，且不发送成功通知。
     */
    @Test
    void failedFreezeBillRollsBackAndDoesNotNotify() {
        when(bills.insert(any(CustomerBill.class))).thenReturn(0);
        assertThrows(BaseServiceException.class, () -> service.addRedYellowPenalty(1L, "user", addRequest()));
        verify(transactions).rollback(any());
        verify(transactions, never()).commit(any());
        verifyNoInteractions(messages);
    }

    /**
     * 冻结失败时不继续保存账单，已写入的记录由事务回滚。
     */
    @Test
    void failedFreezeRollsBackNewRecord() {
        when(funds.toFrozen(anyString(), any(), anyString(), anyString(), eq(true))).thenThrow(new IllegalStateException("freeze failed"));
        assertThrows(IllegalStateException.class, () -> service.addRedYellowPenalty(1L, "user", addRequest()));
        verify(transactions).rollback(any());
        verifyNoInteractions(bills, messages);
    }

    /**
     * 并发请求在余额检查前争用同一个账户锁，不能同时冻结同一份余额。
     *
     * @throws Exception 并发任务或等待失败时抛出
     */
    @Test
    void concurrentAddsCannotFreezeTheSameBalance() throws Exception {
        CountDownLatch frozen = new CountDownLatch(1);
        CountDownLatch finish = new CountDownLatch(1);
        when(funds.toFrozen(anyString(), any(), anyString(), anyString(), eq(true))).thenAnswer(invocation -> {
            assertTrue(mutexes.get(accountLockKey()).isHeldByCurrentThread());
            frozen.countDown();
            assertTrue(finish.await(5, TimeUnit.SECONDS));
            return 1;
        });
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<Boolean> first = executor.submit(() -> service.addRedYellowPenalty(1L, "user", addRequest()));
            assertTrue(frozen.await(5, TimeUnit.SECONDS));
            assertThrows(BaseServiceException.class, () -> service.addRedYellowPenalty(1L, "user", addRequest()));
            finish.countDown();
            assertTrue(first.get(5, TimeUnit.SECONDS));
            verify(funds, times(1)).getActualEffectiveAmount("account");
            verify(funds, times(1)).toFrozen(anyString(), any(), anyString(), anyString(), eq(true));
        } finally {
            finish.countDown();
            executor.shutdownNow();
        }
    }

    /**
     * 余额不足时不保存记录、冻结资金或发送消息。
     */
    @Test
    void insufficientBalanceDoesNotCreateOrFreeze() {
        AddRedYellowPenaltyReqVo request = addRequest();
        request.setPenaltyAmount(new BigDecimal("101.00"));
        assertThrows(BaseServiceException.class, () -> service.addRedYellowPenalty(1L, "user", request));
        verify(records, never()).insert(any(RedYellowPenalty.class));
        verify(funds, never()).toFrozen(anyString(), any(), anyString(), anyString(), anyBoolean());
        verify(transactions).rollback(any());
        verifyNoInteractions(messages);
    }

    /**
     * 即使飞书通知失败，已提交的审批不能在重试时再次扣款。
     */
    @Test
    void notificationFailureDoesNotCauseDuplicateDeduction() {
        when(messages.sendInteractiveTextMessage(anyLong(), anyString(), anyString(), anyString(), anyString(), eq(false)))
                .thenThrow(new IllegalStateException("notification timeout"));
        assertTrue(service.updateApprovalStatus(1L, approvalRequest(3)));
        assertEquals(3, pending.getApprovalStatus());
        assertThrows(BaseServiceException.class, () -> service.updateApprovalStatus(1L, approvalRequest(3)));
        verify(funds, times(1)).reduceTotalAmount(anyString(), any(), anyString(), anyString(), eq(true));
        InOrder order = inOrder(transactions, messages);
        order.verify(transactions).commit(any());
        order.verify(messages).sendInteractiveTextMessage(anyLong(), anyString(), anyString(), anyString(), anyString(), eq(false));
    }

    /**
     * 审批状态更新失败时回滚此前的扣款和账单操作。
     */
    @Test
    void failedStatusWriteRollsBackApproval() {
        when(records.update(isNull(), any(Wrapper.class))).thenReturn(0);
        assertThrows(BaseServiceException.class, () -> service.updateApprovalStatus(1L, approvalRequest(3)));
        verify(transactions).rollback(any());
        verify(transactions, never()).commit(any());
        assertEquals(1, pending.getApprovalStatus());
        verifyNoInteractions(messages);
    }

    /**
     * 拒绝记录时解冻资金并提交记录状态。
     */
    @Test
    void rejectionThawsAndCommits() {
        assertTrue(service.updateApprovalStatus(1L, approvalRequest(2)));
        verify(funds).toThaw(eq("account"), eq(new BigDecimal("70.00")), eq("2"), anyString());
        verify(funds, never()).reduceTotalAmount(anyString(), any(), anyString(), anyString(), anyBoolean());
        verify(transactions).commit(any());
        assertEquals(2, pending.getApprovalStatus());
    }

    /**
     * 非通过或拒绝的状态在加锁、查库及资金操作前被拒绝。
     *
     * @param status 无效的审批目标状态
     */
    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-1, 0, 1, 4, 99})
    void invalidApprovalStatesAreRejected(Integer status) {
        assertThrows(BaseServiceException.class, () -> service.updateApprovalStatus(1L, approvalRequest(status)));
        verifyNoInteractions(records, funds, locks, transactions);
    }

    /**
     * 本人范围不能给其他负责人名下的账户记录新增罚金。
     */
    @Test
    void ownScopeCannotAddPenaltyForAnotherOwner() {
        customer.setResponsId("other-user");
        assertThrows(BaseServiceException.class, () -> service.addRedYellowPenalty(1L, "user", addRequest()));
        verifyNoInteractions(funds, transactions);
    }

    /**
     * 本人范围不能审批其他负责人名下的记录。
     */
    @Test
    void ownScopeCannotApproveAnotherOwnersRecord() {
        customer.setResponsId("other-user");
        assertThrows(BaseServiceException.class, () -> service.updateApprovalStatus(1L, approvalRequest(3)));
        verifyNoInteractions(funds, transactions);
    }

    /**
     * 管理员也必须满足当前企业隔离条件。
     */
    @Test
    void administratorCannotAccessAnotherCorporateCustomer() {
        customer.setCorporateId(2L);
        when(roles.isAdmin("user", "dept")).thenReturn(true);
        assertThrows(BaseServiceException.class, () -> service.addRedYellowPenalty(1L, "user", addRequest()));
        assertThrows(BaseServiceException.class, () -> service.updateApprovalStatus(1L, approvalRequest(3)));
        verifyNoInteractions(funds, transactions);
    }

    /**
     * 全部客户范围仍不能绕过当前操作人的企业归属。
     */
    @Test
    void operatorMustBelongToTheRequestedCorporate() {
        user.setCorporateId(2L);
        assertThrows(BaseServiceException.class, () -> service.addRedYellowPenalty(1L, "user", addRequest()));
        verifyNoInteractions(funds, transactions);
    }

    /**
     * 本人及下属范围允许操作下属客户，并沿用原账户扣罚列表的数据权限。
     */
    @Test
    void subordinateScopeCanAddPenaltyForSubordinateCustomer() {
        customer.setResponsId("subordinate");
        when(menus.queryUserMaxDataScope("user", 11L, "dept")).thenReturn(2);
        SysDept subordinate = new SysDept();
        subordinate.setId("sub-dept");
        when(departments.getNextlevelDept("dept")).thenReturn(List.of(subordinate));
        when(userService.queryByDeptIds(List.of("sub-dept"))).thenReturn(List.of("subordinate"));
        assertTrue(service.addRedYellowPenalty(1L, "user", addRequest()));
        verify(menus).queryUserMaxDataScope("user", 11L, "dept");
    }

    /**
     * 全部客户范围允许操作同企业内的其他负责人客户。
     */
    @Test
    void allScopeCanApproveAnotherOwnersRecord() {
        customer.setResponsId("other-user");
        when(menus.queryUserMaxDataScope("user", 12L, "dept")).thenReturn(3);
        assertTrue(service.updateApprovalStatus(1L, approvalRequest(3)));
    }

    /**
     * 未配置列表数据权限时不能仅凭新增功能权限写入记录。
     */
    @Test
    void missingListDataScopeIsDenied() {
        when(menus.getUserDataScopeMenusFunction(null, "user", "dept")).thenReturn(List.of());
        assertThrows(BaseServiceException.class, () -> service.addRedYellowPenalty(1L, "user", addRequest()));
        verifyNoInteractions(funds, transactions);
    }

    /**
     * 关联选项查询使用原账户扣罚列表的负责人范围，不使用新增按钮的数据范围。
     */
    @Test
    void optionsUseOriginalAccountPenaltyDataScope() {
        service.findAccountPenaltyOptions(1L, "user", "123", 2, 20);
        verify(penalties).findRedYellowOptions(argThat(page -> page.getCurrent() == 2 && page.getSize() == 20),
                eq(1L), eq("123"), eq(List.of("user")));
        verify(menus).queryUserMaxDataScope("user", 11L, "dept");
    }

    /**
     * 关联选项查询缺少原列表数据权限时，不执行记录查询。
     */
    @Test
    void optionsWithoutOriginalScopeAreDenied() {
        when(menus.getUserDataScopeMenusFunction(null, "user", "dept")).thenReturn(List.of());
        assertThrows(BaseServiceException.class, () -> service.findAccountPenaltyOptions(1L, "user", null, 1, 20));
        verify(penalties, never()).findRedYellowOptions(any(), anyLong(), any(), any());
    }

    /**
     * 选中记录后回填客户与账户信息，并列出该客户的资金账户。
     */
    @Test
    void selectedRecordReturnsCustomerAndReserveAccounts() {
        RedYellowPenaltyAccountOptionRespVo option = new RedYellowPenaltyAccountOptionRespVo();
        option.setId(1L);
        option.setCustId("customer");
        option.setCustName("测试客户");
        option.setResponsName("负责人");
        option.setAdvertiserId(123456789L);
        when(penalties.findRedYellowOption(1L, 1L, List.of("user"))).thenReturn(option);
        account.setName("对公备款");
        when(accounts.selectList(any())).thenReturn(List.of(account));
        RedYellowPenaltyAccountDetailRespVo detail = service.getAccountPenaltyDetail(1L, "user", 1L);
        assertEquals("customer", detail.getCustId());
        assertEquals("负责人", detail.getResponsName());
        assertEquals(123456789L, detail.getAdvertiserId());
        assertEquals("account", detail.getReserveAccounts().getFirst().getId());
        assertEquals("对公备款", detail.getReserveAccounts().getFirst().getName());
    }

    /**
     * 无权访问的关联记录不能继续查询客户资金账户。
     */
    @Test
    void inaccessibleDetailDoesNotExposeReserveAccounts() {
        assertThrows(BaseServiceException.class, () -> service.getAccountPenaltyDetail(1L, "user", 99L));
        verify(accounts, never()).selectList(any());
    }

    /**
     * 审批群消息携带客户及账户筛选条件，直接定位待审批列表。
     */
    @Test
    void approvalLinkCarriesCustomerAndAccountFilters() {
        service.addRedYellowPenalty(1L, "user", addRequest());
        ArgumentCaptor<String> link = ArgumentCaptor.forClass(String.class);
        verify(messages).sendInteractiveTextAndButtonMessage(anyLong(), anyString(), anyString(), anyString(),
                anyString(), anyString(), link.capture(), eq(true));
        assertTrue(link.getValue().contains("/#/layout/redYellowPenalty?"));
        assertTrue(link.getValue().contains("custId=customer"));
        assertTrue(link.getValue().contains("approvalStatusCode=1"));
        assertTrue(link.getValue().contains("advertiserName=123456789"));
    }

    /**
     * 通过或拒绝的结果通知都应包含所属客户。
     *
     * @param status 审批目标状态
     */
    @ParameterizedTest
    @ValueSource(ints = {2, 3})
    void approvalResultIncludesCustomer(Integer status) {
        service.updateApprovalStatus(1L, approvalRequest(status));
        ArgumentCaptor<String> content = ArgumentCaptor.forClass(String.class);
        verify(messages).sendInteractiveTextMessage(anyLong(), anyString(), anyString(), anyString(), content.capture(), eq(false));
        assertTrue(content.getValue().contains("所属客户: 测试客户"));
    }

    /**
     * 构造用于验证冻结流程的合法新增请求。
     *
     * @return 关联账户扣罚记录且罚金为 70 的请求
     */
    private AddRedYellowPenaltyReqVo addRequest() {
        AddRedYellowPenaltyReqVo request = new AddRedYellowPenaltyReqVo();
        request.setAccountPenaltyId(1L);
        request.setCardType(1);
        request.setPenaltyAmount(new BigDecimal("70.00"));
        request.setCustReserveAcctId("account");
        return request;
    }

    /**
     * 构造指定目标状态的审批请求。
     *
     * @param status 目标审批状态
     * @return 当前用户审批记录 2 的请求
     */
    private UpdateRedYellowPenaltyApprovalStatusReqVo approvalRequest(Integer status) {
        UpdateRedYellowPenaltyApprovalStatusReqVo request = new UpdateRedYellowPenaltyApprovalStatusReqVo();
        request.setId(2L);
        request.setApprovalStatus(status);
        request.setUpdateUser("user");
        return request;
    }

    /**
     * 获取与现有资金计算服务相同的账户锁名称。
     *
     * @return 测试资金账户的锁名称
     */
    private String accountLockKey() {
        return String.format(RedisKeyConstant.CUST_RESERVE_ACC, "account");
    }
}
