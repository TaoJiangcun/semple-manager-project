package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.base.bean.ocean.AdvancesApproval;
import com.semple.manager.base.bean.ocean.AdvancesDelayApproval;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.bean.ocean.CustomerReserveAcctTranDetail;
import com.semple.manager.base.enums.AdvancesStatusEnum;
import com.semple.manager.base.enums.AdvancesTypeEnum;
import com.semple.manager.base.enums.ReserveTranType;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AdvancesApprovalMapper;
import com.semple.manager.base.mapper.ocean.AdvancesDelayApprovalMapper;
import com.semple.manager.base.mapper.ocean.CustomerReserveAcctMapper;
import com.semple.manager.base.mapper.ocean.CustomerReserveAcctTranDetailMapper;
import com.semple.manager.base.service.ocean.AdvancesApprovalService;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.utils.SupplierWithException;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.GetReserveAmoutRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author zengzhewen
 * @date 2025/6/6 14:40
 * @description: 巨量资金计算工具包类
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ReserveAcctCalculateServiceImpl implements ReserveAcctCalculateService {

    private final CustomerReserveAcctMapper customerReserveAcctMapper;

    private final CustomerReserveAcctTranDetailMapper customerReserveAcctTranDetailMapper;

    private final AdvancesApprovalService advancesApprovalService;

    private final AdvancesApprovalMapper advancesApprovalMapper;

    private final AdvancesDelayApprovalMapper advancesDelayApprovalMapper;

    private final RedissonClientTemplate redissonClientTemplate;

    private final TransactionTemplate transactionTemplate;

    private static final Pattern ADVANCES_USE_PATTERN =
            Pattern.compile("垫款使用金额[：:]\\s*(\\d+(?:\\.\\d+)?)");

    private static final Pattern ADVANCES_ADD_PATTERN =
            Pattern.compile("垫款增加金额[：:]\\s*(\\d+(?:\\.\\d+)?)");


    @Override
    //@Transactional(rollbackFor = Exception.class)
    public CustomerReserveAcct incrTotalAmount(String id, BigDecimal amount, String transNo, String tranType) {
        log.info("加款入参：{},{},{},{}", id, amount, transNo, tranType);
        String lockKey = String.format(RedisKeyConstant.CUST_RESERVE_ACC, id);
        return executeWithLock(lockKey, () -> {
            // 在锁内手动管理事务
            return transactionTemplate.execute(status -> {
                try {
                    log.info("thread id:{} 开始加款锁处理", Thread.currentThread().getId());
                    // 成功获取锁后执行业务逻辑
                    CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectByIdForUpdate(id);
                    log.info("加款-资金账户详情：{}", JSONUtil.toJsonStr(customerReserveAcct));
                    if (customerReserveAcct == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不存在");
                    }

                    //明细解释
                    String description = this.buildDetailDescribe(customerReserveAcct, amount, tranType, null, true);

                    if (customerReserveAcct.getUsedAdvancesAmount().compareTo(BigDecimal.ZERO) > 0) {
                        //本次使用垫款
                        BigDecimal userDk = customerReserveAcct.getUsedAdvancesAmount();

                        // 存在垫款,优先还垫款
                        BigDecimal balance = customerReserveAcct.getUsedAdvancesAmount().subtract(amount);
                        if (balance.compareTo(BigDecimal.ZERO) >= 0) {
                            // 垫款大于打款金额
                            customerReserveAcct.setUsedAdvancesAmount(customerReserveAcct.getUsedAdvancesAmount().subtract(amount));
                            customerReserveAcct.setReserveAmount(BigDecimal.ZERO);
                        } else {
                            // 垫款小于打款金额
                            customerReserveAcct.setUsedAdvancesAmount(BigDecimal.ZERO);
                            customerReserveAcct.setReserveAmount(balance.abs().add(customerReserveAcct.getReserveAmount()));
                        }
                        //垫款变更 = 原垫款 - 先垫款
                        userDk = userDk.subtract(customerReserveAcct.getUsedAdvancesAmount());
                        advancesApprovalService.updateAdvancesUsedAmount(customerReserveAcct.getId(), userDk, amount, null);
                    } else {
                        // 不存在垫款时,新增备款
                        customerReserveAcct.setReserveAmount(customerReserveAcct.getReserveAmount().add(amount));
                        customerReserveAcct.setUsedAdvancesAmount(BigDecimal.ZERO);
                    }

                    CustomerReserveAcctTranDetail customerReserveAcctTranDetail = this.buildTranDetail(customerReserveAcct, amount, transNo, tranType, description);
                    customerReserveAcctMapper.updateReserveAmount(customerReserveAcct);
                    customerReserveAcctTranDetailMapper.insert(customerReserveAcctTranDetail);
                    log.info("thread id:{} 处理加款锁结束", Thread.currentThread().getId());
                    return customerReserveAcct;
                } catch (Exception e) {
                    status.setRollbackOnly();
                    log.error("thread id:{} 处理加款锁异常:{}", Thread.currentThread().getId(), ExceptionUtils.getStackTrace(e));
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金加款失败:" + e.getMessage());
                }
            });
        });
    }


    @Override
    //@Transactional(rollbackFor = Exception.class)
    public CustomerReserveAcct reduceTotalAmount(String id, BigDecimal amount, String transNo, String tranType, boolean isFreeze) {
        log.info("扣款入参：{},{},{},{},{}", id, amount, transNo, tranType, isFreeze);
        String lockKey = String.format(RedisKeyConstant.CUST_RESERVE_ACC, id);
        return executeWithLock(lockKey, () -> {
            // 在锁内手动管理事务
            return transactionTemplate.execute(status -> {
                try {
                    log.info("thread id:{} 开始扣款锁处理", Thread.currentThread().getId());
                    // 成功获取锁后执行业务逻辑
                    CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectByIdForUpdate(id);
                    log.info("扣款-资金账户详情：{}", JSONUtil.toJsonStr(customerReserveAcct));
                    if (customerReserveAcct == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不存在");
                    }

                    //实际可用备款
                    BigDecimal availableReserveAmount = customerReserveAcct.getAvailableReserveAmount();

                    //明细解释
                    String description = this.buildDetailDescribe(customerReserveAcct, amount, tranType, isFreeze, false);

                    //本次使用垫款
                    BigDecimal userDk = BigDecimal.ZERO;

                    //实际可用备款 - 交易金额
                    BigDecimal totalAmount = availableReserveAmount.subtract(amount);
                    if (totalAmount.compareTo(BigDecimal.ZERO) >= 0) {
                        //备款够扣
                        customerReserveAcct.setReserveAmount(totalAmount);
                        customerReserveAcct.setUsedAdvancesAmount(BigDecimal.ZERO);
                    } else {
                        //备款不够扣
                        totalAmount = totalAmount.abs();

                        //本次使用垫款 = 变更后垫款 - 变更前垫款
                        userDk = totalAmount.subtract(customerReserveAcct.getUsedAdvancesAmount());
                        customerReserveAcct.setReserveAmount(BigDecimal.ZERO);
                        customerReserveAcct.setUsedAdvancesAmount(totalAmount);
                    }

                    //本次用到垫款时，变更垫款已用金额
                    if (userDk.compareTo(BigDecimal.ZERO) > 0) {
                        advancesApprovalService.updateAdvancesUsedAmount(customerReserveAcct.getId(), userDk.negate(), amount, null);
                    }

                    //冻结场景释放冻结
                    if (isFreeze) {
                        customerReserveAcct.setFrozenAmount(customerReserveAcct.getFrozenAmount().subtract(amount));
                    }

                    CustomerReserveAcctTranDetail customerReserveAcctTranDetail = this.buildTranDetail(customerReserveAcct, amount.negate(), transNo, tranType, description);
                    customerReserveAcctMapper.updateById(customerReserveAcct);
                    customerReserveAcctTranDetailMapper.insert(customerReserveAcctTranDetail);
                    log.info("thread id:{} 处理扣款锁结束", Thread.currentThread().getId());
                    return customerReserveAcct;
                } catch (Exception e) {
                    status.setRollbackOnly();
                    log.error("thread id:{} 处理扣款锁异常:{}", Thread.currentThread().getId(), ExceptionUtils.getStackTrace(e));
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金扣款失败:" + e.getMessage());
                }
            });
        });
    }


    @Override
    public CustomerReserveAcctTranDetail buildTranDetail(CustomerReserveAcct customerReserveAcct, BigDecimal amount, String transNo, String tranType, String description) {
        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = new CustomerReserveAcctTranDetail();
        customerReserveAcctTranDetail.setTranNo(transNo);
        customerReserveAcctTranDetail.setTranType(tranType);
        customerReserveAcctTranDetail.setReserveFundId(customerReserveAcct.getId());
        customerReserveAcctTranDetail.setTranAmount(amount);
        customerReserveAcctTranDetail.setTotalAmount(customerReserveAcct.getAvailableReserveAmount());
        customerReserveAcctTranDetail.setReserveBalance(customerReserveAcct.getDetailReserveAmountByDetail());
        customerReserveAcctTranDetail.setAdvancesUsedAmount(customerReserveAcct.getDetailUsedAdvancesAmountByDetail());
        customerReserveAcctTranDetail.setDescription(description);

        //提取垫款变更金额
        BigDecimal advancesModifiedAmount = this.parseAdvancesModifiedAmount(description);
        if (advancesModifiedAmount != null) {
            customerReserveAcctTranDetail.setAdvancesModifiedAmount(advancesModifiedAmount);
        }

        return customerReserveAcctTranDetail;
    }

    /**
     * 明细描述
     *
     * @param customerReserveAcct 资金账户
     * @param amount              交易金额
     * @param tranType            交易类型{@link ReserveTranType}
     * @param isFreeze            是否冻结场景 冻结场景里当前冻结金额里面包含了交易金额（只有在扣款场景才需要传）
     * @param isIncr              是否加款 在订单删除场景，即有加款又有扣款，这里用这个字段区分
     * @return
     */
    public String buildDetailDescribe(CustomerReserveAcct customerReserveAcct, BigDecimal amount, String tranType, Boolean isFreeze, Boolean isIncr) {
        ReserveTranType TranTypeEnum = ReserveTranType.getByCode(tranType);

        //扣款场景（包含冻结）
        List<ReserveTranType> reduceEnumList = new ArrayList<ReserveTranType>() {{
            add(ReserveTranType.ADV_RECHARGE);
            add(ReserveTranType.REFUND_CASH);
            add(ReserveTranType.TRANS_SUPPLY);
            add(ReserveTranType.WALLET_RECHARGE);
            add(ReserveTranType.MANUAL_REDUCE);
            add(ReserveTranType.FREEZE);
            add(ReserveTranType.PRIVATE_REDUCE);
            add(ReserveTranType.PUBLIC_REDUCE);
        }};

        //加款场景
        List<ReserveTranType> incrEnumList = new ArrayList<ReserveTranType>() {{
            add(ReserveTranType.CUST_PAY);
            add(ReserveTranType.REFUND_RESERVE);
            add(ReserveTranType.TRANS_RESERVE);
            add(ReserveTranType.MANUAL_INCRE);
            add(ReserveTranType.WALLET_REFUND);
            add(ReserveTranType.PRIVATE_INCRE);
            add(ReserveTranType.RETURN_INCRE);
        }};

        if (incrEnumList.contains(TranTypeEnum)) {
            return this.getIncrStr(customerReserveAcct, amount);
        } else if (reduceEnumList.contains(TranTypeEnum)) {
            String str = "";
            if (TranTypeEnum == ReserveTranType.FREEZE) {
                str = "冻结金额:" + amount.toPlainString() + "，";
            }
            return this.getReduceStr(customerReserveAcct, amount, isFreeze, str);
        } else if (TranTypeEnum == ReserveTranType.THAW) {
            return "解冻金额:" + amount.toPlainString();
        } else if (TranTypeEnum == ReserveTranType.DEDUCT) {
            return "扣除冻结金额:" + amount.toPlainString();
        } else if (TranTypeEnum == ReserveTranType.REMOVE_ORDER) {
            //加款
            if (isIncr) {
                return this.getIncrStr(customerReserveAcct, amount);
            }
            //扣款
            return this.getReduceStr(customerReserveAcct, amount, isFreeze, "");
        } else {
            return "无";
        }
    }

    /**
     * 加款描述
     *
     * @param customerReserveAcct
     * @param amount
     * @return
     */
    private String getIncrStr(CustomerReserveAcct customerReserveAcct, BigDecimal amount) {
        if (customerReserveAcct.getUsedAdvancesAmount().compareTo(BigDecimal.ZERO) > 0) {
            //使用垫款
            if (customerReserveAcct.getUsedAdvancesAmount().subtract(amount).compareTo(BigDecimal.ZERO) >= 0) {
                //垫款大于交易金额
                return "垫款增加金额:" + amount.toPlainString();
            } else {
                //垫款小于交易金额
                return "备款增加金额:" + amount.subtract(customerReserveAcct.getUsedAdvancesAmount()).toPlainString() + "，垫款增加金额:" + customerReserveAcct.getUsedAdvancesAmount().toPlainString();
            }
        } else {
            //不使用垫款
            return "备款增加金额:" + amount.toPlainString();
        }
    }

    /**
     * 扣款描述
     *
     * @param customerReserveAcct
     * @param amount
     * @param isFreeze
     * @param str
     * @return
     */
    private String getReduceStr(CustomerReserveAcct customerReserveAcct, BigDecimal amount, Boolean isFreeze, String str) {

        //这笔交易之前的冻结金额
        BigDecimal beforeFrozenAmount = isFreeze ? customerReserveAcct.getFrozenAmount().subtract(amount) : customerReserveAcct.getFrozenAmount();
        //可用金额
        BigDecimal availableAmount = customerReserveAcct.getReserveAmount().subtract(beforeFrozenAmount);

        if (availableAmount.compareTo(amount) >= 0) {
            //备款可用余额大于交易金额时，使用备款
            str += "备款使用金额:" + amount.toPlainString();
        } else if (availableAmount.compareTo(BigDecimal.ZERO) <= 0) {
            //备款可用余额为0，使用垫款
            str += "垫款使用金额:" + amount.toPlainString();
        } else {
            //大于0，小于交易金额，就是部分备款部分垫款
            str += "备款使用金额:" + availableAmount.toPlainString() + "，垫款使用金额:" + amount.subtract(availableAmount).toPlainString();
        }
        return str;
    }

    @Override
    //@Transactional(rollbackFor = Exception.class)
    public Integer toFrozen(String id, BigDecimal amount, String transNo, String tranType, boolean hasDetail) {
        log.info("冻结入参：{},{},{},{},{}", id, amount, transNo, tranType, hasDetail);
        String lockKey = String.format(RedisKeyConstant.CUST_RESERVE_ACC, id);
        return executeWithLock(lockKey, () -> {
            // 在锁内手动管理事务
            return transactionTemplate.execute(status -> {
                try {
                    log.info("thread id:{} 开始冻结锁处理", Thread.currentThread().getId());
                    // 成功获取锁后执行业务逻辑
                    CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectByIdForUpdate(id);
                    log.info("冻结-资金账户详情：{}", JSONUtil.toJsonStr(customerReserveAcct));
                    if (customerReserveAcct == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不存在");
                    }

                    String description = this.buildDetailDescribe(customerReserveAcct, amount, tranType, false, null);

                    customerReserveAcct.setFrozenAmount(customerReserveAcct.getFrozenAmount().add(amount));
                    if (hasDetail) {
                        CustomerReserveAcctTranDetail customerReserveAcctTranDetail = this.buildTranDetail(customerReserveAcct, amount.negate(), transNo, tranType, description);
                        customerReserveAcctTranDetailMapper.insert(customerReserveAcctTranDetail);
                    }
                    int isSuccess = customerReserveAcctMapper.updateById(customerReserveAcct);
                    log.info("thread id:{} 处理冻结锁结束", Thread.currentThread().getId());
                    return isSuccess;
                } catch (Exception e) {
                    status.setRollbackOnly();
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金冻结失败:" + e.getMessage());
                }
            });
        });
    }

    @Override
    //@Transactional(rollbackFor = Exception.class)
    public Integer toThaw(String id, BigDecimal amount, String transNo, String tranType) {
        log.info("解冻入参：{},{},{},{},{}", id, amount, transNo, tranType);
        String lockKey = String.format(RedisKeyConstant.CUST_RESERVE_ACC, id);
        return executeWithLock(lockKey, () -> {
            // 在锁内手动管理事务
            return transactionTemplate.execute(status -> {
                try {
                    log.info("thread id:{} 开始解冻锁处理", Thread.currentThread().getId());
                    // 成功获取锁后执行业务逻辑
                    CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectByIdForUpdate(id);
                    log.info("解冻-资金账户详情：{}", JSONUtil.toJsonStr(customerReserveAcct));
                    if (customerReserveAcct == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金账户不存在");
                    }

                    //明细解释
                    String description = this.buildDetailDescribe(customerReserveAcct, amount, tranType, null, null);

                    if (customerReserveAcct.getUsedAdvancesAmount().compareTo(BigDecimal.ZERO) > 0) {
                        // 存在垫款,优先还垫款

                        BigDecimal balance = customerReserveAcct.getUsedAdvancesAmount().subtract(amount);
                        //需归还垫款金额：垫款大于解冻金额时为交易金额，小于时为垫款金额
                        BigDecimal userDk = balance.compareTo(BigDecimal.ZERO) >= 0 ? amount : customerReserveAcct.getUsedAdvancesAmount();

                        customerReserveAcct.setUsedAdvancesAmount(customerReserveAcct.getUsedAdvancesAmount().subtract(userDk));
                        customerReserveAcct.setReserveAmount(customerReserveAcct.getReserveAmount().subtract(userDk));
                        advancesApprovalService.updateAdvancesUsedAmount(customerReserveAcct.getId(), userDk, amount, null);
                    }

                    customerReserveAcct.setFrozenAmount(customerReserveAcct.getFrozenAmount().subtract(amount));

                    CustomerReserveAcctTranDetail customerReserveAcctTranDetail = this.buildTranDetail(customerReserveAcct, amount, transNo, tranType, description);
                    customerReserveAcctMapper.updateById(customerReserveAcct);
                    log.info("thread id:{} 处理解冻锁结束", Thread.currentThread().getId());
                    return customerReserveAcctTranDetailMapper.insert(customerReserveAcctTranDetail);
                } catch (Exception e) {
                    status.setRollbackOnly();
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "资金解冻失败:" + e.getMessage());
                }
            });
        });
    }

    @Override
    public GetReserveAmoutRespVo getActualEffectiveAmount(String id) {
        // 获取备款账户
        CustomerReserveAcct customerReserveAcct = customerReserveAcctMapper.selectById(id);
        if (customerReserveAcct == null) {
            log.error("未获取到备款账户信息，id={}", id);
            return null;
        }
        BigDecimal availableAmout = customerReserveAcct.getActualAvailableAmount();
        BigDecimal availableAdvances = BigDecimal.ZERO;
        Boolean isAvailableAdvances = true;
        // 获取备款账户关联的垫款信息
        LambdaQueryWrapper<AdvancesApproval> advancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
        advancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getReserveAcctId, id)
                .eq(AdvancesApproval::getDeleted, 1)
                .eq(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.IN_EFFECT.getCode())
                .orderByDesc(AdvancesApproval::getCreateTime);
        List<AdvancesApproval> advancesApprovals = advancesApprovalMapper.selectList(advancesApprovalLambdaQueryWrapper);
        if (CollectionUtil.isNotEmpty(advancesApprovals)) {
            // 判断当是否为非垫款时间
            if (StringUtils.isNotEmpty(advancesApprovals.get(0).getNoAdvanceTime())) {
                LocalDate now = LocalDate.now();
                if (advancesApprovals.get(0).getNoAdvanceType() == 1) {
                    String[] noAdvanceTimes = advancesApprovals.get(0).getNoAdvanceTime().split("_");
                    // 按月
                    int dayOfMonth = now.getDayOfMonth();
                    for (String noAdvanceTime : noAdvanceTimes) {
                        if (Integer.parseInt(noAdvanceTime) == dayOfMonth) {
                            isAvailableAdvances = false;
                            break;
                        }
                    }

                } else {
                    // 按周
                    String[] weeks = advancesApprovals.get(0).getNoAdvanceTime().split("_");
                    for (String week : weeks) {
                        if (now.getDayOfWeek().getValue() == this.getDayOfWeekCalendar(week).getValue()) {
                            isAvailableAdvances = false;
                            break;
                        }
                    }
                }
            }
            // 判断垫款类型, 当为临时垫款时,需统计所有生效中的临时垫款额度
            if (advancesApprovals.get(0).getAdvancesType().equals(AdvancesTypeEnum.TEMPORARY.getCode())) {
                // 判断临时垫款是否存在逾期,存在逾期,不可使用垫款额度
                LambdaQueryWrapper<AdvancesApproval> tempAdvancesApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
                tempAdvancesApprovalLambdaQueryWrapper.eq(AdvancesApproval::getAdvancesType, AdvancesTypeEnum.TEMPORARY.getCode())
                        .eq(AdvancesApproval::getReserveAcctId, id)
                        .eq(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.OVERDUE.getCode());
                Long count = advancesApprovalMapper.selectCount(tempAdvancesApprovalLambdaQueryWrapper);
                if (count == 0) {
                    // 获取所有临时垫款额度
                    LambdaQueryWrapper<AdvancesApproval> tempAdvancesApprovalLambdaQueryWrapper1 = new LambdaQueryWrapper<>();
                    tempAdvancesApprovalLambdaQueryWrapper1.eq(AdvancesApproval::getAdvancesType, AdvancesTypeEnum.TEMPORARY.getCode())
                            .eq(AdvancesApproval::getReserveAcctId, id)
                            .eq(AdvancesApproval::getAdvancesStatus, AdvancesStatusEnum.IN_EFFECT.getCode())
                            .orderByAsc(AdvancesApproval::getCreateTime);
                    List<AdvancesApproval> temAdvancesApprovals = advancesApprovalMapper.selectList(tempAdvancesApprovalLambdaQueryWrapper1);
                    BigDecimal totalAmount = BigDecimal.ZERO;
                    for (int i = 0; i < temAdvancesApprovals.size(); i++) {
                        totalAmount = totalAmount.add(temAdvancesApprovals.get(i).getAmount());
                    }
                    availableAmout = availableAmout.add(totalAmount);
                    availableAdvances = availableAdvances.add(totalAmount);
                }
            } else {
                // 不为临时垫款时,获取临时垫款额度
                LambdaQueryWrapper<AdvancesDelayApproval> advancesDelayApprovalLambdaQueryWrapper = new LambdaQueryWrapper<>();
                advancesDelayApprovalLambdaQueryWrapper.eq(AdvancesDelayApproval::getAdvancesId, advancesApprovals.get(0).getId())
                        .eq(AdvancesDelayApproval::getDeleted, 1)
                        .eq(AdvancesDelayApproval::getStatus, 1)
                        .ge(AdvancesDelayApproval::getDelayReturnTime, new Date())
                        .orderByDesc(AdvancesDelayApproval::getCreateTime)
                        .last("limit 1");
                AdvancesDelayApproval advancesDelayApproval = advancesDelayApprovalMapper.selectOne(advancesDelayApprovalLambdaQueryWrapper);
                if (advancesDelayApproval != null && advancesDelayApproval.getAddAmount() != null) {
                    availableAmout = availableAmout.add(advancesApprovals.get(0).getAmount()).add(advancesDelayApproval.getAddAmount());
                    availableAdvances = availableAdvances.add(advancesApprovals.get(0).getAmount()).add(advancesDelayApproval.getAddAmount());
                } else {
                    availableAmout = availableAmout.add(advancesApprovals.get(0).getAmount());
                    availableAdvances = availableAdvances.add(advancesApprovals.get(0).getAmount());
                }
            }
        }
        GetReserveAmoutRespVo respVo = new GetReserveAmoutRespVo();
        respVo.setAvailableAmout(availableAmout);
        respVo.setAvailableAdvances(availableAdvances);
        respVo.setId(id);
        respVo.setCustId(customerReserveAcct.getCustId());
        respVo.setName(customerReserveAcct.getName());
        respVo.setIsAvailableAdvances(isAvailableAdvances);
        return respVo;
    }


    private DayOfWeek getDayOfWeekCalendar(String week) {
        switch (week) {
            case "一":
                return DayOfWeek.MONDAY;
            case "二":
                return DayOfWeek.TUESDAY;
            case "三":
                return DayOfWeek.WEDNESDAY;
            case "四":
                return DayOfWeek.THURSDAY;
            case "五":
                return DayOfWeek.FRIDAY;
            case "六":
                return DayOfWeek.SATURDAY;
            case "日":
                return DayOfWeek.SUNDAY;
            default:
                return DayOfWeek.MONDAY;
        }
    }


    /**
     * 加锁通用方法
     *
     * @param lockKey 锁的key
     * @param task
     * @param <T>
     * @return
     * @throws BaseServiceException
     */
    public <T> T executeWithLock(String lockKey, SupplierWithException<T> task) throws BaseServiceException {
        boolean isLocked = false;
        try {
            isLocked = redissonClientTemplate.tryLock(lockKey, TimeUnit.SECONDS, 20, 5);
            log.info("Thread id： {}，获取锁结果：{}", Thread.currentThread().getId(), isLocked);
            if (isLocked) {
                // 执行业务逻辑
                T t = task.get();
                return t;
            }

            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "等待获取锁失败");
        } catch (Exception e) {
            log.error("锁执行失败：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "无法在指定时间内获取锁");
        } finally {
            if (isLocked) {

                log.info("Thread id： {}，释放锁：{}", Thread.currentThread().getId(), isLocked);
                //释放锁
                redissonClientTemplate.unlock(lockKey);
            }
        }
    }

    /**
     * 垫款使用返回负数；垫款增加返回正数；无垫款描述返回 null。
     */
    public BigDecimal parseAdvancesModifiedAmount(String description) {
        if (description == null || description.isEmpty()) {
            return null;
        }

        Matcher useMatcher = ADVANCES_USE_PATTERN.matcher(description);
        if (useMatcher.find()) {
            return new BigDecimal(useMatcher.group(1)).negate();
        }

        Matcher addMatcher = ADVANCES_ADD_PATTERN.matcher(description);
        if (addMatcher.find()) {
            return new BigDecimal(addMatcher.group(1));
        }

        return null;
    }

}
