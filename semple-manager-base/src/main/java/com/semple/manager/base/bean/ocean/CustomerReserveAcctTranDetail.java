package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.semple.manager.base.enums.ReserveTranType;

import java.math.BigDecimal;

/**
 * @ClassName CustomerReserveAcctTranDetail
 * @Description 客户备款账户交易明细
 * @Author aofaming
 * @Date 2024/7/26 11:41
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerReserveAcctTranDetail extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 所属备款账户id
    private String reserveFundId;

    /**
     * 交易类型{@link ReserveTranType}
     */
    private String tranType;

    //交易金额
    private BigDecimal tranAmount;

    //账户余额
    private BigDecimal totalAmount;

    // 备款余额
    private BigDecimal reserveBalance;

    // 垫款已用金额
    private BigDecimal advancesUsedAmount;

    // 备款变更金额
    private BigDecimal reserveModifiedAmount;

    // 垫款变更金额
    private BigDecimal advancesModifiedAmount;

    /**
     * 描述
     */
    private String description;

    //交易编号
    private String tranNo;
}
