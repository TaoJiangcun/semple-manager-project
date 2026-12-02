package com.semple.manager.base.vo.req;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2026/7/7 17:22
 * @description:
 */
@Data
public class CalculateAgentProfitReqVo {
    /**
     * 交易金额
     */
    private String transactionAmount;
    /**
     * 交易类型
     */
    private Integer tranType;
    /**
     * 是否对公
     */
    private boolean isPublic;
    /**
     * 客户实付
     */
    private String paymentAmount;
    /**
     * 对私利润系数
     */
    private BigDecimal profitCoefficient;
    /**
     * 代理商实付
     */
    private BigDecimal agentRebateAmount;
    /**
     * 客户前返
     */
    private String rebatePoint;
    /**
     * 客户后返
     */
    private String rebateAfterPolicy;
    /**
     * 客户返点类型
     */
    private String rebateTypeName;

    /**
     * 代理商前返
     */
    private String agentRebatePoint;
    /**
     * 代理商后返
     */
    private String agentRebateAfterPolicy;
    /**
     * 代理商返点类型
     */
    private String agentRebateTypeName;
}
