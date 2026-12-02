package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.tx.TxTransRecord;
import com.semple.manager.base.bean.xhs.XhsAcctTypeInfo;
import com.semple.manager.base.bean.xhs.XhsCustomerReserveAcct;
import com.semple.manager.base.interceptor.BigDecimalToStringSerializer;
import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/8/11 14:16
 * @description: 巨量二代订单详情
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("trans_record_ocean_detail_secondary")
public class TransRecordOceanDetailSecondary extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 所属客户 {@link CustomerInfo#getId()}
     */
    private String custId;

    /**
     * 广告账户id {link AdvertiserAcctInfo#getSubAdvertiserId}
     */
    private String advertiserId;

    /**
     * 广告账户名称 {link AdvertiserAcctInfo#getSubAdvertiserName}
     */
    private String advertiserName;

    /**
     * 系统标签
     */
    private String systemTagName;

    /**
     * 系统标签id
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
     * 行业分类名称
     */
    private String industryClassName;

    /**
     * 行业分类
     */
    private Long industryClassId;

    /**
     * 备款账户 {@link XhsCustomerReserveAcct#getName()}
     */
    private String customerReserveName;

    /**
     * 备款账户id {@link XhsCustomerReserveAcct#getId()}
     */
    private String customerReserveId;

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
     * 关联充值id {@link TransRecordOceanDetailSecondary#getId()}
     */
    private String tranOutId;

    /**
     * 交易id {@link TxTransRecord#getId()}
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
}
