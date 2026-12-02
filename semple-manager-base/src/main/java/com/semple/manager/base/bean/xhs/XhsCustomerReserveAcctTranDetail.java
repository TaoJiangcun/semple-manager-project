package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.enums.ReserveTranType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/3/12 17:42
 * @description: 小红书客户备款账户交易明细
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_customer_reserve_acct_tran_detail")
public class XhsCustomerReserveAcctTranDetail extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 所属备款账户id {@link XhsCustomerReserveAcct#getId()}
     */
    private String reserveFundId;

    /**
     * 交易类型 {@link ReserveTranType}
     */
    private String tranType;

    /**
     * 交易金额
     */
    private BigDecimal tranAmount;

    /**
     * 账户余额
     */
    private BigDecimal totalAmount;

    /**
     * 备款余额
     */
    private BigDecimal reserveBalance;

    /**
     * 垫款已用金额
     */
    private BigDecimal advancesUsedAmount;

    /**
     * 备款变更金额
     */
    private BigDecimal reserveModifiedAmount;

    /**
     * 垫款变更金额
     */
    private BigDecimal advancesModifiedAmount;

    /**
     * 交易编号
     */
    private String tranNo;

    /**
     * 描述
     */
    private String description;
}
