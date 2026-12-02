package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.AgentInfo;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.bean.ocean.CustomerInfo;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.interceptor.BigDecimalToStringSerializer;
import com.semple.manager.utils.enums.TransferStatusEnum;
import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/8/11 14:16
 * @description: 腾讯——转账交易记录表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tx_trans_record")
public class TxTransRecord extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 所属客户 {@link CustomerInfo#getId()}
     */
    private String custId;

    /**
     * 代理商id {@link AgentInfo#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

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
     * 备款账户id {@link CustomerReserveAcct#getId()}
     */
    private String customerReserveId;

    /**
     * 转入账户id（充值:收款账户转广告账户，退款:广告账户转收款账户）
     */
    private String tranInAdvId;

    /**
     * 转入账户名称
     */
    private String tranInAdvName;

    /**
     * 转出账户id（充值:收款账户转广告账户，退款:广告账户转收款账户）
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
