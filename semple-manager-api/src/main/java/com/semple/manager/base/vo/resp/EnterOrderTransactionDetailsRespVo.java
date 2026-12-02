package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.semple.manager.base.vo.req.TransactionDetailsPointReqVo;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/1/7 14:30
 * @description: 交易明细
 */
@Data
public class EnterOrderTransactionDetailsRespVo {

    /**
     * uuid
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 类型 充值或退款 {link TransferTypeEnum#getName()}
     */
    private String type;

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
     * 返点相关信息 (返点、返点类型名称、实付金额、资金账户、资金账户ID)
     * 正常只有一条，充值场景 如果用户配了对公对私账户，需要用户选择用哪个，这里就做list让用户选。
     * 退款、转账场景都只有1个元素，充值场景可能2个
     */
    private List<TransactionDetailsPointReqVo> pointInfoList;

    /**
     * 代理商名称
     */
    private String agentName;

    /**
     * 账户分类
     */
    private String acctTypeName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    /**
     * 小红书账户分类ID
     */
    private String xhsAcctTypeId;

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
     * 关联充值单
     */
    private String relationTransNo;

    /**
     * 关联充值记录详情id
     */
    @JsonIgnore
    private String tranOutId;

    /**
     * 资金账户id
     */
    private String customerReserveId;

    /**
     * 资金账户名称
     */
    private String customerReserveName;

    /**
     * 代理商返点
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal agentRebatePolicy;

    /**
     * 代理商后返
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal agentRebateAfterPolicy;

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


    /**
     * 对私利润系数
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal profitCoefficient;

}
