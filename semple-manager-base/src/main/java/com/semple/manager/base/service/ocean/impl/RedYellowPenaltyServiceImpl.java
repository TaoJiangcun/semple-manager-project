package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.common.core.constants.enums.BillType;
import com.semple.common.redis.util.RedisUtils;
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.base.bean.CustomerBill;
import com.semple.manager.base.bean.ocean.*;
import com.semple.manager.base.bean.system.SysMenu;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.enums.ApprovalStatusLocalEnum;
import com.semple.manager.base.enums.RedYellowCardTypeEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.CustomerBillMapper;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.*;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddRedYellowPenaltyReqVo;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.base.vo.req.QueryRedYellowPenaltyReqVo;
import com.semple.manager.base.vo.req.UpdateRedYellowPenaltyApprovalStatusReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.feign.out.FeiShuImFeignService;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.GlobalConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 红黄牌扣罚服务实现，处理罚金冻结、审批扣款或解冻及飞书通知。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@Slf4j
@Service
public class RedYellowPenaltyServiceImpl extends ServiceImpl<RedYellowPenaltyMapper, RedYellowPenalty> implements RedYellowPenaltyService {

    @Autowired
    private AccountPenaltyMapper accountPenaltyMapper;
    @Autowired
    private CustomerInfoMapper customerInfoMapper;
    @Autowired
    private CustomerReserveAcctMapper customerReserveAcctMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private FeiShuImFeignService feiShuImFeignService;
    @Autowired
    private ReserveAcctCalculateService reserveAcctCalculateService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private CorporateConfigService corporateConfigService;
    @Autowired
    private MessageGroupInfoService messageGroupInfoService;
    @Autowired
    private RedissonClientTemplate redissonClientTemplate;
    @Autowired
    private CustomerBillMapper customerBillMapper;
    @Autowired
    private PlatformTransactionManager transactionManager;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private SysRoleService sysRoleService;
    @Autowired
    private SysMenuService sysMenuService;
    @Autowired
    private SysDeptService sysDeptService;

    /**
     * {@inheritDoc}
     */
    @Override
    public Boolean addRedYellowPenalty(Long corporateId, String userId, AddRedYellowPenaltyReqVo reqVo) {
        // 校验关联的账户扣罚记录是否存在
        AccountPenalty accountPenalty = accountPenaltyMapper.selectById(reqVo.getAccountPenaltyId());
        if (accountPenalty == null || !Integer.valueOf(1).equals(accountPenalty.getDeleted())) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "关联的账户扣罚记录不存在");
        }

        // 校验红黄牌类型
        RedYellowCardTypeEnum cardTypeEnum = RedYellowCardTypeEnum.getByCode(reqVo.getCardType());
        if (cardTypeEnum == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "红黄牌类型不正确");
        }

        // 获取客户信息
        CustomerInfo customerInfo = requireCustomerAccess(corporateId, userId, accountPenalty.getCustId(),
                "accountPenalty:find:page");

        // 获取资金账户信息
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectOne(
                new LambdaQueryWrapper<>(CustomerReserveAcct.class)
                        .eq(CustomerReserveAcct::getId, reqVo.getCustReserveAcctId())
                        .eq(CustomerReserveAcct::getDeleted, 1));
        if (customerReserveAcct == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未获取到资金账户信息");
        }

        // 校验资金账户是否属于当前客户
        if (!customerReserveAcct.getCustId().equals(customerInfo.getId())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "资金账户不属于当前客户");
        }

        RedYellowPenalty redYellowPenalty = executeAccountTransaction(customerReserveAcct.getId(), customerInfo.getId(), () -> {
            BigDecimal penaltyAmount = reqVo.getPenaltyAmount().setScale(2, RoundingMode.HALF_EVEN);

            // 判断资金账户余额是否足够抵扣罚金
            GetReserveAmoutRespVo actualEffectiveAmount = reserveAcctCalculateService.getActualEffectiveAmount(customerReserveAcct.getId());
            if (actualEffectiveAmount == null || actualEffectiveAmount.getAvailableAmout() == null
                    || actualEffectiveAmount.getAvailableAmout().compareTo(penaltyAmount) < 0) {
                throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "当前资金账户余额不足以抵扣当前罚金");
            }

            // 保存红黄牌扣罚记录
            RedYellowPenalty record = new RedYellowPenalty();
            record.setAccountPenaltyId(accountPenalty.getId());
            record.setCustId(customerInfo.getId());
            record.setAdvertiserId(accountPenalty.getAdvertiserId());
            record.setAdvertiserName(accountPenalty.getAdvertiserName());
            record.setCardType(reqVo.getCardType());
            record.setPenaltyAmount(penaltyAmount);
            record.setCustReserveAcctId(customerReserveAcct.getId());
            record.setRemark(reqVo.getRemark());
            record.setApprovalStatus(ApprovalStatusLocalEnum.PENDING.getCode());
            record.setCreateBy(userId);
            record.setUpdateBy(userId);
            requireWriteSuccess(baseMapper.insert(record), "保存红黄牌扣罚记录失败");

            // 冻结罚金
            requireWriteSuccess(reserveAcctCalculateService.toFrozen(customerReserveAcct.getId(), penaltyAmount,
                    record.getId().toString(), ReserveTranType.FREEZE.getCode(), true), "冻结罚金失败");

            // 保存冻结账单
            CustomerBill customerBill = new CustomerBill();
            customerBill.setCustId(customerReserveAcct.getCustId());
            customerBill.setTranAmount(penaltyAmount);
            customerBill.setTruthAmount(penaltyAmount.negate());
            customerBill.setTranId(record.getId().toString());
            customerBill.setReserveFundId(customerReserveAcct.getId());
            customerBill.setTranContent(BillType.RED_YELLOW_PENALTY_FREEZE.getDesc());
            customerBill.setTranCode(BillType.RED_YELLOW_PENALTY_FREEZE.getCode());
            customerBill.setTranTime(new Date());
            requireWriteSuccess(customerBillMapper.insert(customerBill), "保存冻结账单失败");
            return record;
        });

        sendNotificationSafely(redYellowPenalty.getId(), () -> sendApprovalReminder(corporateId, userId,
                accountPenalty, customerInfo, cardTypeEnum, redYellowPenalty.getPenaltyAmount()));
        return true;
    }

    /**
     * 在新增记录及冻结事务提交后发送群审批提醒。
     *
     * @param corporateId    企业 ID
     * @param userId         申请人 ID
     * @param accountPenalty 关联的账户扣罚记录
     * @param customerInfo   所属客户信息
     * @param cardTypeEnum   红黄牌类型
     * @param penaltyAmount  扣罚金额
     */
    private void sendApprovalReminder(Long corporateId, String userId, AccountPenalty accountPenalty,
                                      CustomerInfo customerInfo, RedYellowCardTypeEnum cardTypeEnum, BigDecimal penaltyAmount) {
        // 发送飞书审批提醒消息到群聊
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        SysUser sysUser = sysUserMapper.selectOne(new LambdaQueryWrapper<>(SysUser.class)
                .eq(SysUser::getDeleted, 1).eq(SysUser::getId, userId));
        MessageGroupInfoRespVo messageGroupInfoRespVo = messageGroupInfoService.queryMessageInfo(corporateId, "红黄牌扣罚审批提醒");
        CorporateConfigRespVo domain = corporateConfigService.findByCorporateIdAndCorporateConfigTypeName(corporateId, "DOMAIN");

        if (StringUtils.hasLength(tenantAccessToken) && messageGroupInfoRespVo != null && domain != null && sysUser != null) {
            StringBuilder content = new StringBuilder();
            content.append("所属客户: ").append(customerInfo.getCustName()).append("\n");
            content.append("账户ID: ").append(accountPenalty.getAdvertiserId()).append("\n");
            content.append("账户名称: ").append(accountPenalty.getAdvertiserName()).append("\n");
            content.append("红黄牌类型: ").append(cardTypeEnum.getValue()).append("\n");
            content.append("扣罚金额: ").append(penaltyAmount).append("\n");
            content.append("申请人: ").append(sysUser.getUserName()).append("\n");
            content.append("请及时去审批: ").append("\n");
            String route = UriComponentsBuilder.fromPath("/layout/redYellowPenalty")
                    .queryParam("custId", accountPenalty.getCustId())
                    .queryParam("approvalStatusCode", ApprovalStatusLocalEnum.PENDING.getCode())
                    .queryParam("advertiserName", accountPenalty.getAdvertiserId())
                    .build().encode().toUriString();
            String buttonUrl = domain.getConfig() + "/#" + route;
            feiShuImFeignService.sendInteractiveTextAndButtonMessage(corporateId, tenantAccessToken,
                    messageGroupInfoRespVo.getGroupId(), "你有一条红黄牌扣罚记录待审批",
                    content.toString(), "去审批", buttonUrl, true);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Boolean updateApprovalStatus(Long corporateId, UpdateRedYellowPenaltyApprovalStatusReqVo reqVo) {
        if (!ApprovalStatusLocalEnum.APPROVED.getCode().equals(reqVo.getApprovalStatus())
                && !ApprovalStatusLocalEnum.REJECTED.getCode().equals(reqVo.getApprovalStatus())) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "审批状态只能为已拒绝或已同意");
        }

        String lockKey = String.format(RedisKeyConstant.RED_YELLOW_PENALTY_UPDATE_STATUS_LOCK_KEY, reqVo.getId());
        RedYellowPenalty approvedRecord = executeWithLock(lockKey, () -> {
            RedYellowPenalty record = baseMapper.selectById(reqVo.getId());
            if (record == null || !Integer.valueOf(1).equals(record.getDeleted())) {
                throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "红黄牌扣罚记录未找到");
            }
            requireCustomerAccess(corporateId, reqVo.getUpdateUser(), record.getCustId(), "redYellowPenalty:find:page");

            return executeAccountTransaction(record.getCustReserveAcctId(), record.getCustId(), () -> {
                // 资金账户与审批记录的行锁均持有到事务结束，锁超时或进程切换也不能重复审批。
                RedYellowPenalty current = baseMapper.selectByIdForUpdate(reqVo.getId());
                if (current == null) {
                    throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "红黄牌扣罚记录未找到");
                }
                requireCustomerAccess(corporateId, reqVo.getUpdateUser(), current.getCustId(), "redYellowPenalty:find:page");
                if (!Objects.equals(record.getCustReserveAcctId(), current.getCustReserveAcctId())
                        || !Objects.equals(record.getCustId(), current.getCustId())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "扣罚记录关联账户已变更，请刷新后重试");
                }
                if (!ApprovalStatusLocalEnum.PENDING.getCode().equals(current.getApprovalStatus())) {
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "红黄牌扣罚记录已审批通过或拒绝，不可修改");
                }

                BillType billType;
                if (ApprovalStatusLocalEnum.REJECTED.getCode().equals(reqVo.getApprovalStatus())) {
                    requireWriteSuccess(reserveAcctCalculateService.toThaw(current.getCustReserveAcctId(),
                            current.getPenaltyAmount(), current.getId().toString(), ReserveTranType.THAW.getCode()), "解冻罚金失败");
                    billType = BillType.RED_YELLOW_PENALTY_THAW;
                } else {
                    if (reserveAcctCalculateService.reduceTotalAmount(current.getCustReserveAcctId(),
                            current.getPenaltyAmount(), current.getId().toString(), ReserveTranType.DEDUCT.getCode(), true) == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "扣除罚金失败");
                    }
                    billType = BillType.RED_YELLOW_PENALTY_DEDUCT;
                }

                CustomerBill bill = new CustomerBill();
                bill.setCustId(current.getCustId());
                bill.setTranAmount(current.getPenaltyAmount());
                bill.setTruthAmount(billType == BillType.RED_YELLOW_PENALTY_THAW
                        ? current.getPenaltyAmount() : current.getPenaltyAmount().negate());
                bill.setTranId(current.getId().toString());
                bill.setReserveFundId(current.getCustReserveAcctId());
                bill.setTranContent(billType.getDesc());
                bill.setTranCode(billType.getCode());
                bill.setPlatformId(GlobalConstant.PLATFORM_OCEAN_ID);
                bill.setTranTime(new Date());
                requireWriteSuccess(customerBillMapper.insert(bill), "保存审批账单失败");

                LambdaUpdateWrapper<RedYellowPenalty> update = new LambdaUpdateWrapper<RedYellowPenalty>()
                        .eq(RedYellowPenalty::getId, current.getId())
                        .eq(RedYellowPenalty::getApprovalStatus, ApprovalStatusLocalEnum.PENDING.getCode())
                        .set(RedYellowPenalty::getApprovalStatus, reqVo.getApprovalStatus())
                        .set(RedYellowPenalty::getUpdateBy, reqVo.getUpdateUser());
                requireWriteSuccess(baseMapper.update(null, update), "更新审批状态失败");
                current.setApprovalStatus(reqVo.getApprovalStatus());
                current.setUpdateBy(reqVo.getUpdateUser());
                return current;
            });
        });

        sendNotificationSafely(approvedRecord.getId(), () -> sendApprovalResult(corporateId, approvedRecord));
        return true;
    }

    /**
     * 在审批资金事务提交后通知申请人。
     *
     * @param corporateId 企业 ID
     * @param record      已完成审批的扣罚记录
     */
    private void sendApprovalResult(Long corporateId, RedYellowPenalty record) {
        RedYellowCardTypeEnum cardTypeEnum = RedYellowCardTypeEnum.getByCode(record.getCardType());
        StringBuilder content = new StringBuilder();
        content.append("审批结果: ").append(Objects.requireNonNull(ApprovalStatusLocalEnum.getByCode(record.getApprovalStatus())).getValue()).append("\n");
        CustomerInfo customer = customerInfoMapper.selectOne(new LambdaQueryWrapper<>(CustomerInfo.class)
                .eq(CustomerInfo::getId, record.getCustId())
                .eq(CustomerInfo::getCorporateId, corporateId)
                .eq(CustomerInfo::getDeleted, 1));
        content.append("所属客户: ").append(customer != null ? customer.getCustName() : "").append("\n");
        content.append("账户ID: ").append(record.getAdvertiserId()).append("\n");
        content.append("账户名称: ").append(record.getAdvertiserName()).append("\n");
        content.append("红黄牌类型: ").append(cardTypeEnum != null ? cardTypeEnum.getValue() : "").append("\n");
        content.append("扣罚金额: ").append(record.getPenaltyAmount()).append("\n");
        SysUser sysUser = sysUserMapper.selectOne(new LambdaQueryWrapper<>(SysUser.class)
                .eq(SysUser::getDeleted, 1).eq(SysUser::getId, record.getCreateBy()));
        if (sysUser != null) {
            content.append("申请人: ").append(sysUser.getUserName()).append("\n");
        }
        String tenantAccessToken = redisUtils.get(String.format(RedisKeyConstant.FEISHU_TENANT_ACCESS_TOKEN_KEY, corporateId));
        if (StringUtils.hasLength(tenantAccessToken) && sysUser != null) {
            feiShuImFeignService.sendInteractiveTextMessage(corporateId, tenantAccessToken,
                    sysUser.getOpenUserId(), "红黄牌扣罚审批结果通知", content.toString(), false);
        }
    }

    /**
     * 按指定列表的数据权限检查客户归属，同时强制隔离企业。
     *
     * @param corporateId 企业 ID
     * @param userId      当前操作人 ID
     * @param custId      客户 ID
     * @param permission  应沿用数据范围的列表权限标识
     * @return 当前操作人有权访问的客户信息
     */
    private CustomerInfo requireCustomerAccess(Long corporateId, String userId, String custId, String permission) {
        if (corporateId == null || !StringUtils.hasText(userId) || !StringUtils.hasText(custId)) {
            throw new BaseServiceException(ExceptionEnum.AUTH_FAIL);
        }
        CustomerInfo customer = customerInfoMapper.selectOne(new LambdaQueryWrapper<>(CustomerInfo.class)
                .eq(CustomerInfo::getId, custId)
                .eq(CustomerInfo::getCorporateId, corporateId)
                .eq(CustomerInfo::getDeleted, 1));
        List<String> responsibleIds = resolveResponsibleIds(corporateId, userId, permission);
        if (customer == null || !Objects.equals(corporateId, customer.getCorporateId())
                || (responsibleIds != null && !responsibleIds.contains(customer.getResponsId()))) {
            throw new BaseServiceException(ExceptionEnum.AUTH_FAIL);
        }
        return customer;
    }

    /**
     * 解析指定列表的数据范围，关联记录查询和提交校验使用相同规则。
     *
     * @param corporateId 企业 ID
     * @param userId      当前操作人 ID
     * @param permission  列表权限标识
     * @return 可访问的负责人 ID；null 表示当前企业全部客户，无权限时抛出异常
     */
    private List<String> resolveResponsibleIds(Long corporateId, String userId, String permission) {
        if (corporateId == null || !StringUtils.hasText(userId)) {
            throw new BaseServiceException(ExceptionEnum.AUTH_FAIL);
        }
        SysUser user = sysUserService.queryById(userId);
        if (user == null || !Objects.equals(corporateId, user.getCorporateId())) {
            throw new BaseServiceException(ExceptionEnum.AUTH_FAIL);
        }
        if (sysRoleService.isAdmin(userId, user.getDeptId())) {
            return null;
        }
        List<SysMenu> menus = sysMenuService.getUserDataScopeMenusFunction(null, userId, user.getDeptId());
        if (!CollectionUtils.isEmpty(menus)) {
            for (SysMenu menu : menus) {
                if (!permission.equals(menu.getPerms())) {
                    continue;
                }
                Integer scope = sysMenuService.queryUserMaxDataScope(userId, menu.getMenuId(), user.getDeptId());
                if (BaseConstant.DATASCOPE_ALL.equals(scope)) {
                    return null;
                }
                if (BaseConstant.DATASCOPE_OWN.equals(scope)) {
                    return List.of(userId);
                }
                if (BaseConstant.DATASCOPE_OWN_AND_SUBORDINATE.equals(scope)) {
                    List<String> responsibleIds = new ArrayList<>();
                    responsibleIds.add(userId);
                    if (StringUtils.hasText(user.getDeptId())) {
                        List<SysDept> departments = sysDeptService.getNextlevelDept(user.getDeptId());
                        if (!CollectionUtils.isEmpty(departments)) {
                            List<String> deptIds = new ArrayList<>();
                            for (SysDept department : departments) {
                                deptIds.add(department.getId());
                            }
                            List<String> subordinateIds = sysUserService.queryByDeptIds(deptIds);
                            if (subordinateIds != null) {
                                responsibleIds.addAll(subordinateIds);
                            }
                        }
                    }
                    return responsibleIds;
                }
            }
        }
        throw new BaseServiceException(ExceptionEnum.AUTH_FAIL);
    }

    /**
     * 在共享资金账户锁内提交独立事务，余额检查及资金变更共用账户行锁。
     *
     * @param <T>       业务处理结果类型
     * @param accountId 资金账户 ID
     * @param custId    预期所属客户 ID
     * @param task      同一事务内执行的记录、资金及账单操作
     * @return 事务提交后的业务结果
     */
    private <T> T executeAccountTransaction(String accountId, String custId, Supplier<T> task) {
        String lockKey = String.format(RedisKeyConstant.CUST_RESERVE_ACC, accountId);
        return executeWithLock(lockKey, () -> {
            TransactionTemplate transaction = new TransactionTemplate(transactionManager);
            // 独立事务确保方法返回前已提交；读已提交避免等待账户锁后仍读取旧余额快照。
            transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
            return transaction.execute(status -> {
                CustomerReserveAcct account = customerReserveAcctMapper.selectByIdForUpdate(accountId);
                if (account == null || !Integer.valueOf(1).equals(account.getDeleted())
                        || !Objects.equals(custId, account.getCustId())) {
                    throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "资金账户不存在或不属于当前客户");
                }
                return task.get();
            });
        });
    }

    /**
     * 持有可重入分布式锁执行业务，失败时不继续执行资金操作。
     *
     * @param <T>     业务结果类型
     * @param lockKey 锁名称
     * @param task    获取锁后执行的业务
     * @return 业务结果
     */
    private <T> T executeWithLock(String lockKey, Supplier<T> task) {
        if (!redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 0, -1)) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "操作频繁，请稍后再试");
        }
        try {
            return task.get();
        } finally {
            redissonClientTemplate.unlock(lockKey);
        }
    }

    /**
     * 校验数据库或资金写入结果，使失败操作触发事务回滚。
     *
     * @param rows    受影响行数
     * @param message 写入失败时的提示
     */
    private void requireWriteSuccess(Integer rows, String message) {
        if (rows == null || rows != 1) {
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), message);
        }
    }

    /**
     * 隔离事务提交后的通知异常，避免调用方重试已完成的资金业务。
     *
     * @param recordId     扣罚记录 ID
     * @param notification 待发送的通知
     */
    private void sendNotificationSafely(Long recordId, Runnable notification) {
        try {
            notification.run();
        } catch (Exception e) {
            log.error("红黄牌扣罚通知发送失败，资金事务已提交，recordId:{}", recordId, e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<QueryRedYellowPenaltyRespVo> findPage(Long corporateId, QueryRedYellowPenaltyReqVo query) {
        if (corporateId == null) {
            throw new BaseServiceException(ExceptionEnum.AUTH_FAIL);
        }
        return baseMapper.findPage(new Page<>(query.getPageIndex(), query.getPageSize()), corporateId, query);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<RedYellowPenaltyAccountOptionRespVo> findAccountPenaltyOptions(Long corporateId, String userId,
                                                                               String keyword, Integer pageIndex, Integer pageSize) {
        if (pageIndex == null || pageIndex < 1 || pageSize == null || pageSize < 1) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "分页参数必须大于0");
        }
        List<String> responsibleIds = resolveResponsibleIds(corporateId, userId, "accountPenalty:find:page");
        return accountPenaltyMapper.findRedYellowOptions(new Page<>(pageIndex, pageSize), corporateId, keyword, responsibleIds);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public RedYellowPenaltyAccountDetailRespVo getAccountPenaltyDetail(Long corporateId, String userId, Long id) {
        List<String> responsibleIds = resolveResponsibleIds(corporateId, userId, "accountPenalty:find:page");
        RedYellowPenaltyAccountOptionRespVo option = accountPenaltyMapper.findRedYellowOption(id, corporateId, responsibleIds);
        if (option == null) {
            throw new BaseServiceException(ExceptionEnum.AUTH_FAIL);
        }
        RedYellowPenaltyAccountDetailRespVo detail = BeanUtil.copyProperties(option, RedYellowPenaltyAccountDetailRespVo.class);
        List<CustomerReserveAcct> accounts = customerReserveAcctMapper.selectList(new LambdaQueryWrapper<>(CustomerReserveAcct.class)
                .eq(CustomerReserveAcct::getCustId, option.getCustId())
                .eq(CustomerReserveAcct::getDeleted, 1));
        detail.setReserveAccounts(accounts.stream().map(account -> {
            RedYellowPenaltyAccountDetailRespVo.ReserveAccount reserve = new RedYellowPenaltyAccountDetailRespVo.ReserveAccount();
            reserve.setId(account.getId());
            reserve.setName(account.getName());
            return reserve;
        }).toList());
        return detail;
    }
}
