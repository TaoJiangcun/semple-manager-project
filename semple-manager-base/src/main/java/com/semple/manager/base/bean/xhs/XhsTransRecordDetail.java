package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.bean.ocean.RebateType;
import com.semple.manager.base.interceptor.BigDecimalToStringSerializer;
import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/3/19 18:16
 * @description: 转账交易明细表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_trans_record_detail")
public class XhsTransRecordDetail extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 所属客户 {@link XhsCustomerInfo#getId()}
     */
    private String custId;

    /**
     * 广告账户id {@link XhsAdvertiserAcctInfo#getSubAdvertiserId}
     */
    private String advertiserId;

    /**
     * 广告账户名称 {@link XhsAdvertiserAcctInfo#getSubAdvertiserName}
     */
    private String advertiserName;

    /**
     * 系统标签（小红书目前没有账户分类）
     */
    private String systemTagName;

    /**
     * 系统标签id（小红书目前没有账户分类）
     */
    private Long systemTagId;

    /**
     * 账户分类名称 {@link XhsAcctTypeInfo#getAcctTypeName()}
     */
    private String acctTypeName;

    /**
     * 账户分类 {@link XhsAcctTypeInfo#getId()}
     */
    private Long acctTypeId;

    /**
     * 备款账户 {@link XhsCustomerReserveAcct#getName()}
     */
    private String customerReserveName;

    /**
     * 备款账户id {@link XhsCustomerReserveAcct#getId()}
     */
    private String customerReserveId;

    /**
     * 行业分类 （小红书目前没有账户分类）
     */
    private String industryClassName;

    /**
     * 行业分类 （小红书目前没有账户分类）
     */
    private Long industryClassId;

    /**
     * 代理商 {@link AgentInfo#getAgentName()}
     */
    private String agentName;

    /**
     * 代理商id {@link AgentInfo#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 营销平台
     */
    private String platformName;

    /**
     * 金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal amount;

    /**
     * 返点后金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal rebateAmount;

    /**
     * 返点政策
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal rebatePolicy;

    /**
     * 返点类型 {@link RebateType#getRebateTypeName()}
     */
    private String rebateTypeName;

    /**
     * 交易编号
     */
    private String transNo;

    /**
     * 关联充值id {@link XhsTransRecordDetail#getId()}
     */
    private String tranOutId;

    /**
     * 交易id {@link XhsTransRecord#getId()}
     */
    private String tranId;

    /**
     * 交易类型 {@link TransferTypeEnum} 详情记录只有充值和退款，没有转账
     */
    private Integer tranType;

    /**
     * 交易时间
     */
    private Date tranTime;

    /**
     * 钱包类型（0：现金 1：授信）
     */
    private Integer walletType;
}
