package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.interceptor.BigDecimalToStringSerializer;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import com.semple.manager.base.enums.XhsTransferCapitalTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/3/19 18:16
 * @description: 转账交易记录表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_trans_record")
public class XhsTransRecord extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 所属客户 {@link XhsCustomerInfo#getId()}
     */
    private String custId;

    /**
     * 代理商id {@link AgentInfo#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 账户类型  {@link XhsAcctTypeInfo#getAcctTypeName()}
     */
    private String acctTypeName;

    /**
     * 账户类型  {@link XhsAcctTypeInfo#getId()}
     */
    private Long acctTypeId;

    /**
     * 实际的代理商id，调用巨量接口 代理商id传这个
     */
    private String acctId;

    /**
     * 交易编号
     */
    private String transNo;

    /**
     * 交易凭证
     */
    private String tranVoucher;

    /**
     * 转账资金类型 {@link XhsTransferCapitalTypeEnum}
     */
    private String tranCapitalType;

    /**
     * 交易金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal amount;

    /**
     * 返点后金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal rebateAmount;

    /**
     * 剩余金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal remainAmount;

    /**
     * 返点政策
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal rebatePolicy;

    /**
     * 返点类型
     */
    private String rebateTypeName;

    /**
     * 备款账户id {@link XhsCustomerReserveAcct#getId()}
     */
    private String customerReserveId;

    /**
     * 转入账户id（充值:收款账户转广告账户，退款:广告账户转收款账户）
     * 收款账户 {@link XhsRecipientInfo#getId()}
     * 广告账户 {@link XhsAdvertiserAcctInfo#getSubAdvertiserId()}
     */
    private String tranInAdvId;

    /**
     * 转入账户名称
     */
    private String tranInAdvName;

    /**
     * 转出账户id（充值:收款账户转广告账户，退款:广告账户转收款账户）
     * 收款账户 {@link XhsRecipientInfo#getId()}
     * 广告账户 {@link XhsAdvertiserAcctInfo#getSubAdvertiserId()}
     */
    private String tranOutAdvId;

    /**
     * 转出账户名称
     */
    private String tranOutAdvName;

    /**
     * 交易类型 {@link TransferTypeEnum}
     */
    private Integer tranType;

    /**
     * 交易时间
     */
    private Date tranTime;

    /**
     * 交易状态 {@link TransferStatusEnum}
     */
    private Integer tranStatus;

    /**
     * 失败原因
     */
    private String reason;

    /**
     * 订单类型 1:自动交易 2:手动补录
     */
    private Integer orderType;

    /**
     * 是否改变资金（1：改变  0：不改变）
     */
    private Integer changeReserve;

    /**
     * 扣除资金备注
     */
    private String deductFundRemark;
}
