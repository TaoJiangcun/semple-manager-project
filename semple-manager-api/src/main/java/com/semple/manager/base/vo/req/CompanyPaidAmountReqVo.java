package com.semple.manager.base.vo.req;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2026/5/13 9:35
 * @description:
 */
@Data
public class CompanyPaidAmountReqVo {

    /**
     * 客户返点类型
     */
    private String rebateTypeName;

    /**
     * 返点政策
     */
    private String rebatePoint;

    /**
     * 交易金额
     */
    private BigDecimal transactionAmount;

    /**
     * 代理商实付
     */
    private BigDecimal agentRebateAmount;

    /**
     * 资金账户id
     */
    private String customerReserveId;

    /**
     * 广告账户id
     */
    private String accountId;

    /**
     * 公司ID
     */
    private Long corporateId;
}
