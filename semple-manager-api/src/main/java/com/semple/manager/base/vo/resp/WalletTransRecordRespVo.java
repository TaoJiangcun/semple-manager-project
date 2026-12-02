package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.annotation.ExcelColumn;
import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月10日 18:05
 * @description
 */
@Data
public class WalletTransRecordRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private String id;

    /**
     * 所属客户
     */
    private String custId;

    private String custName;

    private String responsName;

    private String responsDept;

    /**
     * 账户id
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
     * 账户分类名称
     */
    private String acctTypeName;

    /**
     * 账户分类id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    /**
     * 交易金额
     */
    private BigDecimal amount;

     /**
      * 实付金额
      */
    private BigDecimal paidAmount;

    /**
     * 实充金额
     */
    private BigDecimal actualRechargeAmount;

    /**
     * 返点政策
     */
    private BigDecimal rebatePolicy;

    private String tranOutWalletType;

    private String tranInWalletType;

    /**
     * 返点类型名称
     */
    private String rebateTypeName;

    /**
     * 返点后金额
     */
    private BigDecimal rebateAmount;

    /**
     * 剩余金额
     */
    private BigDecimal remainAmount;

    /**
     * 备款账户id
     */
    private String customerReserveId;

    /**
     * 转入钱包id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranInWalletId;

    /**
     * 转入钱包名称
     */
    private String tranInWalletName;

    /**
     * 转出钱包id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranOutWalletId;

    /**
     * 转出钱包名称
     */
    private String tranOutWalletName;

    /**
     * 交易类型 {@link TransferTypeEnum}
     */
    private Integer tranType;

    private String tranTypeName;

    /**
     * 交易时间
     */
    private String tranTime;

    /**
     * 交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败
     */
    private Integer tranStatus;
    private String tranStatusDesc;

    /**
     * 失败原因
     */
    private String reason;

    /**
     * 订单类型 1:自动交易 2:手动补录
     */
    private Integer orderType;
    private String orderTypeDesc;

}
