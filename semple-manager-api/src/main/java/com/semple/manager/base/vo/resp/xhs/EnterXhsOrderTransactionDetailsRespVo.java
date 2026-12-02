package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/1/7 14:30
 * @description: 交易明细
 */
@Data
public class EnterXhsOrderTransactionDetailsRespVo {

    /**
     * 交易明细id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 交易类型
     * 1：充值 2：退款
     */
    private Integer type;

    /**
     * 广告账户id
     */
    private String accountId;

    /**
     * 广告账户名称
     */
    private String accountName;

    /**
     * 交易金额
     */
    private String transactionAmount;

    /**
     * 返点类型名称
     */
    private String rebateTypeName;

    /**
     * 返点政策
     */
    private String rebatePoint;

    /**
     * 实付金额
     */
    private String paymentAmount;

    /**
     * 所属客户
     */
    private String custName;

    /**
     * 负责人
     */
    private String responName;

    /**
     * 商务
     */
    private String businessName;

    /**
     * 负责人部门
     */
    private String responseDept;

    /**
     * 资金账户
     */
    private String fundAccountName;

    /**
     * 代理商名称
     */
    private String agentName;

    /**
     * 关联充值记录id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long relationTransId;

    /**
     * 关联充值编号
     */
    private String relationRechargeNo;

    /**
     * 账户分类
     */
    private String acctTypeName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    /**
     * 行业分类
     */
    private String industryTypeName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long industryTypeId;

    /**
     * 系统标签
     */
    private String systemTagName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long systemTagId;

    /**
     * 代理商返点
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal agentRebatePolicy;

    /**
     * 返点类型名称
     */
    private String agentRebateTypeName;

    /**
     * 代理商实付金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal agentRebateAmount;

    /**
     * 代理商利润
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal agentProfit;


}
