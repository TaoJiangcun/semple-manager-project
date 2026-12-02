package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import com.semple.manager.utils.enums.TransferStatusEnum;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/11/7 15:20
 * @description: 腾讯钱包导出记录
 */
@Data
public class ExportTxWalletRecordVo {

    /**
     * 交易时间（yyyy-MM-dd HH:mm:ss）
     */
    @ExcelColumn(title = "交易时间", value = 0)
    private String transactionTime;

    /**
     * 交易类型（1：充值  2：退款）
     */
    @ExcelColumn(title = "交易类型", value = 1)
    private String tranTypeName;
    private Integer type;

    /**
     * 转出钱包名称
     */
    @ExcelColumn(title = "转出钱包名称", value = 3)
    private String tranOutAdvName;

    /**
     * 转出钱包id
     */
    @ExcelColumn(title = "转出钱包id", value = 2)
    private String tranOutAdvId;

    /**
     * 转入钱包名称
     */
    @ExcelColumn(title = "转入钱包名称", value = 5)
    private String tranInAdvName;

    /**
     * 转入钱包id
     */
    @ExcelColumn(title = "转入钱包id", value = 4)
    private String tranInAdvId;

    /**
     * 交易金额（单位：元）
     */
    @ExcelColumn(title = "交易金额", value = 6)
    private String amount;

    /**
     * 实付金额（单位：元 带正负号）
     */
    @ExcelColumn(title = "实付金额", value = 7)
    private String paymentAmount;

    /**
     * 剩余金额
     */
    @ExcelColumn(title = "剩余金额", value = 8)
    private String remainAmount;

    /**
     * 所属客户
     */
    @ExcelColumn(title = "所属客户", value = 9)
    private String custName;

    /**
     * 负责人
     */
    @ExcelColumn(title = "负责人", value = 10)
    private String responInfo;

    /**
     * 交易编号
     */
    @ExcelColumn(title = "交易编号", value = 11)
    private String transNo;

    /**
     * 订单类型 1:自动交易 2:手动补录
     */
    @ExcelColumn(title = "订单类型", value = 12)
    private String orderTypeStr;
    private Integer orderType;

    /**
     * 交易状态 {@link TransferStatusEnum}
     */
    @ExcelColumn(title = "交易状态", value = 13)
    private String tranStatusStr;
    private Integer tranStatus;

    /**
     * 失败原因
     */
    @ExcelColumn(title = "失败原因", value = 14)
    private String reason;
}
