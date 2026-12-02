package com.semple.manager.base.service.ocean;

import com.semple.manager.base.bean.ocean.AgentReserveAcct;
import com.semple.manager.base.bean.ocean.AgentReserveAcctTranDetail;
import com.semple.manager.base.enums.ReserveTranType;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2026/04/29 16:57
 * @description: 代理商资金计算类
 */
public interface AgentReserveAcctCalculateService {

    /**
     * 退款场景（资金账户加钱）
     * @param id 资金账户ID
     * @param amount 交易金额
     * @param transNo 交易编号
     * @param tranType 交易类型{@link ReserveTranType}
     */
    AgentReserveAcct incrTotalAmount(String id, BigDecimal amount, String transNo, String tranType,String platformId);

    /**
     * 充值场景（资金账户扣钱）
     * @param id 资金账户ID
     * @param amount 交易金额
     * @param transNo 交易编号
     * @param tranType 交易类型{@link ReserveTranType}
     */
    AgentReserveAcct reduceTotalAmount(String id, BigDecimal amount, String transNo, String tranType,String platformId);

    /**
     * 构建明细
     * @param agentReserveAcct 资金账户
     * @param amount 交易金额 这里需要区分正负，扣款负数，加款正数
     * @param transNo 交易编号
     * @param tranType 交易类型{@link ReserveTranType}
     */
    AgentReserveAcctTranDetail buildTranDetail(AgentReserveAcct agentReserveAcct, BigDecimal amount, String transNo, String tranType,String platformId);

}
