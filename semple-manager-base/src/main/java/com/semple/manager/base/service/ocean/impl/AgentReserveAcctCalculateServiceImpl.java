package com.semple.manager.base.service.ocean.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.semple.common.redis.util.RedissonClientTemplate;
import com.semple.manager.base.bean.ocean.AgentReserveAcct;
import com.semple.manager.base.bean.ocean.AgentReserveAcctTranDetail;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.AgentReserveAcctMapper;
import com.semple.manager.base.mapper.ocean.AgentReserveAcctTranDetailMapper;
import com.semple.manager.base.service.ocean.AgentReserveAcctCalculateService;
import com.semple.manager.base.utils.SupplierWithException;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.utils.constant.RedisKeyConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

/**
 * @author zengzhewen
 * @date 2026/04/29 16:57
 * @description: 代理商资金计算工具包类
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AgentReserveAcctCalculateServiceImpl implements AgentReserveAcctCalculateService {

    private final AgentReserveAcctMapper agentReserveAcctMapper;

    private final AgentReserveAcctTranDetailMapper agentReserveAcctTranDetailMapper;

    private final RedissonClientTemplate redissonClientTemplate;

    private final TransactionTemplate transactionTemplate;


    @Override
    //@Transactional(rollbackFor = Exception.class)
    public AgentReserveAcct incrTotalAmount(String id, BigDecimal amount, String transNo, String tranType,String platformId) {
        log.info("代理商——加款入参：{},{},{},{}", id, amount, transNo, tranType);
        String lockKey = String.format(RedisKeyConstant.AGENT_RESERVE_ACC, id);
        return executeWithLock(lockKey, () -> {
            // 在锁内手动管理事务
            return transactionTemplate.execute(status -> {
                try {
                    log.info("代理商——thread id:{} 开始加款锁处理", Thread.currentThread().getId());
                    // 成功获取锁后执行业务逻辑
                    AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectByIdForUpdate(id);
                    log.info("代理商——加款-资金账户详情：{}", JSONUtil.toJsonStr(agentReserveAcct));
                    if (agentReserveAcct == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商资金账户不存在");
                    }

                    agentReserveAcct.setReserveAmount(agentReserveAcct.getReserveAmount().add(amount));

                    AgentReserveAcctTranDetail agentReserveAcctTranDetail = this.buildTranDetail(agentReserveAcct, amount, transNo, tranType,platformId);
                    agentReserveAcctMapper.update(new LambdaUpdateWrapper<AgentReserveAcct>()
                            .eq(AgentReserveAcct::getId, agentReserveAcct.getId())
                            .set(AgentReserveAcct::getReserveAmount, agentReserveAcct.getReserveAmount()));
                    agentReserveAcctTranDetailMapper.insert(agentReserveAcctTranDetail);
                    log.info("代理商——thread id:{} 处理加款锁结束", Thread.currentThread().getId());
                    return agentReserveAcct;
                } catch (Exception e) {
                    status.setRollbackOnly();
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商资金加款失败:" + e.getMessage());
                }
            });
        });
    }


    @Override
    //@Transactional(rollbackFor = Exception.class)
    public AgentReserveAcct reduceTotalAmount(String id, BigDecimal amount, String transNo, String tranType,String platformId) {
        log.info("代理商——扣款入参：{},{},{},{}", id, amount, transNo, tranType);
        String lockKey = String.format(RedisKeyConstant.CUST_RESERVE_ACC, id);
        return executeWithLock(lockKey, () -> {
            // 在锁内手动管理事务
            return transactionTemplate.execute(status -> {
                try {
                    log.info("代理商——thread id:{} 开始扣款锁处理", Thread.currentThread().getId());
                    // 成功获取锁后执行业务逻辑
                    AgentReserveAcct agentReserveAcct = agentReserveAcctMapper.selectByIdForUpdate(id);
                    log.info("代理商——扣款-资金账户详情：{}", JSONUtil.toJsonStr(agentReserveAcct));
                    if (agentReserveAcct == null) {
                        throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商资金账户不存在");
                    }

                    agentReserveAcct.setReserveAmount(agentReserveAcct.getReserveAmount().subtract(amount));

                    AgentReserveAcctTranDetail agentReserveAcctTranDetail = this.buildTranDetail(agentReserveAcct, amount.negate(), transNo, tranType,platformId);
                    agentReserveAcctMapper.update(new LambdaUpdateWrapper<AgentReserveAcct>()
                            .eq(AgentReserveAcct::getId, agentReserveAcct.getId())
                            .set(AgentReserveAcct::getReserveAmount, agentReserveAcct.getReserveAmount()));
                    agentReserveAcctTranDetailMapper.insert(agentReserveAcctTranDetail);
                    log.info("代理商——thread id:{} 处理扣款锁结束", Thread.currentThread().getId());
                    return agentReserveAcct;
                } catch (Exception e) {
                    status.setRollbackOnly();
                    throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "代理商资金扣款失败:" + e.getMessage());
                }
            });
        });
    }


    @Override
    public AgentReserveAcctTranDetail buildTranDetail(AgentReserveAcct agentReserveAcct, BigDecimal amount, String transNo, String tranType,String platformId) {
        AgentReserveAcctTranDetail tranDetail = new AgentReserveAcctTranDetail();
        tranDetail.setTranNo(transNo);
        tranDetail.setTranType(tranType);
        tranDetail.setReserveFundId(agentReserveAcct.getId());
        tranDetail.setTranAmount(amount);
        tranDetail.setTotalAmount(agentReserveAcct.getReserveAmount());
        tranDetail.setPlatformId(platformId);
        return tranDetail;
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
            log.info("代理商——Thread id： {}，获取锁结果：{}", Thread.currentThread().getId(), isLocked);
            if (isLocked) {
                // 执行业务逻辑
                T t = task.get();
                return t;
            }

            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "等待获取锁失败");
        } catch (Exception e) {
            log.error("代理商——锁执行失败：{}", ExceptionUtils.getThrowables(e));
            throw new BaseServiceException(ExceptionEnum.SYSTEM_ERROR.getCode(), "无法在指定时间内获取锁");
        } finally {
            if (isLocked) {

                log.info("代理商——Thread id： {}，释放锁：{}", Thread.currentThread().getId(), isLocked);
                //释放锁
                redissonClientTemplate.unlock(lockKey);
            }
        }
    }

}
