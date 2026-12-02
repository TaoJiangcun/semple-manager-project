package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName GetRechargeListRespVo
 * @Description 获取广告账户充值记录vo
 * @Author aofaming
 * @Date 2024/5/22 19:18
 * @Version 1.0
 */
@Data
public class GetAdvRechargeRespVo implements Serializable {


    /**
     * id
     */
    private String id;
    /**
     * 客户id
     */
    private String custId;

    /**
     * 代理商id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 代理商名称
     */
    private String agentName;

    /**
     * 账户分类
     */
    private String acctTypeName;
    private Long acctTypeId;

    /**
     * 交易编号
     */
    private String transNo;

    /**
     * 交易凭证
     */
    private String tranVoucher;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 退款处理中已冻结的金额
     */
    private BigDecimal frozenAmount;

    /**
     * 返点后金额
     */
    private BigDecimal rebateAmount;


    /**
     * 备款账户
     */
    private String customerReserveId;

    /**
     * 备款账户
     */
    private String customerReserveName;


    /**
     * 转入账户ID
     */
    private String tranInAdvId;

    /**
     * 转入账户名称
     */
    private String tranInAdvName;

    /**
     * 转出账户ID
     */
    private String tranOutAdvId;

    /**
     * 转出账户名称
     */
    private String tranOutAdvName;

    /**
     * 返点政策
     */
    private BigDecimal rebatePolicy;

    /**
     * 返点类型名称
     */
    private String rebateTypeName;

    /**
     * 已退金额
     */
    private BigDecimal refundAmount;


    private BigDecimal agentRebatePolicy;


    private String agentRebateTypeName;

    /**
     * 交易时间
     */
    private Date tranTime;

    /**
     * 行业分类
     */
    private String industryClassName;
    private Long industryClassId;

    /**
     * 系统标签
     */
    private String systemTagName;
    private Long systemTagId;

    /**
     * 交易记录id
     */
    private Long tranRecordId;

    /**
     * 业务类型 打款账户类型 BUSINESS_TO_BUSINESS 对公，BUSINESS_TO_BUSINESS对私
     */
    private String businessType;

    /**
     * 钱包类型（0：现金 1：授信）
     */
    private Integer walletType;
}
