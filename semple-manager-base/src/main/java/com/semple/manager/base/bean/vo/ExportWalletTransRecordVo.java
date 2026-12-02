package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.annotation.ExcelColumn;
import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月13日 10:02
 * @description
 */
@Data
public class ExportWalletTransRecordVo {

    @ExcelColumn(value = 0, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 1, title = "负责人")
    private String responsName;


    /**
     * 交易编号
     */
    @ExcelColumn(value = 2, title = "交易编号")
    private String transNo;

    /**
     * 账户分类名称
     */
    @ExcelColumn(value = 3, title = "账户分类名称")
    private String acctTypeName;

    /**
     * 账户分类id
     */
    @ExcelColumn(value = 4, title = "账户分类ID")
    private Long acctTypeId;

    /**
     * 交易金额
     */
    @ExcelColumn(value = 5, title = "发起金额")
    private BigDecimal amount;

    /**
     * 实付金额
     */
    @ExcelColumn(value = 6, title = "实付金额")
    private BigDecimal paidAmount;

    /**
     * 返点后金额
     */
    @ExcelColumn(value = 7, title = "实充金额")
    private BigDecimal actualRechargeAmount;

    /**
     * 剩余金额
     */
    @ExcelColumn(value = 8, title = "剩余金额")
    private BigDecimal remainAmount;


    /**
     * 转入钱包id
     */
    @ExcelColumn(value = 9, title = "转入钱包ID")
    private Long tranInWalletId;

    /**
     * 转入钱包名称
     */
    @ExcelColumn(value = 10, title = "转入钱包名称")
    private String tranInWalletName;

    @ExcelColumn(value = 11, title = "转入钱包类型")
    private String tranInWalletType;

    /**
     * 转出钱包id
     */
    @ExcelColumn(value = 12, title = "转出钱包ID")
    private Long tranOutWalletId;

    /**
     * 转出钱包名称
     */
    @ExcelColumn(value = 13, title = "转出钱包名称")
    private String tranOutWalletName;

    @ExcelColumn(value = 14, title = "转出钱包类型")
    private String tranOutWalletType;

    /**
     * 交易类型 {@link TransferTypeEnum}
     */
    @ExcelColumn(value = 15, title = "交易类型")
    private String tranTypeName;

    /**
     * 交易时间
     */
    @ExcelColumn(value = 16, title = "交易时间")
    private String tranTime;

    /**
     * 交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败
     */
    @ExcelColumn(value = 17, title = "交易状态")
    private String tranStatusDesc;

    /**
     * 订单类型 1:自动交易 2:手动补录
     */
    @ExcelColumn(value = 18, title = "订单类型")
    private String orderTypeDesc;
}
