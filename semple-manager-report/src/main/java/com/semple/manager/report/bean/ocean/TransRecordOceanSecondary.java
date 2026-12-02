package com.semple.manager.report.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import com.semple.manager.report.bean.BaseEntity;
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
 * @description: 巨量二代订单
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("trans_record_ocean_secondary")
public class TransRecordOceanSecondary extends BaseEntity implements Serializable {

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
     * 代理商id {@link com.semple.manager.report.bean.AgentInfo#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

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
     * 备款账户id {link CustomerReserveAcct#getId()}
     */
    private String customerReserveId;

    /**
     * 交易账户id（充值:收款账户转广告账户，退款:广告账户转收款账户）
     */
    private String advertiserId;

    /**
     * 交易账户名称
     */
    private String advertiserName;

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
     * 订单类型 1:自动交易 2:手动补录
     */
    private Integer orderType;

    /**
     * 是否改变资金（1：改变  0：不改变）
     */
    private Integer changeReserve;

    private String remark;
}
