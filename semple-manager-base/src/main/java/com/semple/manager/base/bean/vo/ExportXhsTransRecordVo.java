package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import com.semple.manager.utils.enums.TransferStatusEnum;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/4/22 17:08
 * @description: 小红书账户交易导出
 */
@Data
public class ExportXhsTransRecordVo {

    /**
     * 交易时间
     */
    @ExcelColumn(value = 0, title = "交易时间")
    private String transactionTime;

    /**
     * 交易类型
     * 1：充值 2：退款
     */
    @ExcelColumn(value = 1, title = "交易类型")
    private String typeStr;
    private Integer type;

    /**
     * 转入账户id
     */
    @ExcelColumn(value = 2, title = "转入账户id")
    private String tranInAdvId;

    /**
     * 转入账户名称
     */
    @ExcelColumn(value = 3, title = "转入账户名称")
    private String tranInAdvName;

    /**
     * 转出账户id
     */
    @ExcelColumn(value = 4, title = "转出账户id")
    private String tranOutAdvId;

    /**
     * 转出账户名称
     */
    @ExcelColumn(value = 5, title = "转出账户名称")
    private String tranOutAdvName;

    /**
     * 交易金额（单位：元）
     */
    @ExcelColumn(value = 6, title = "交易金额")
    private String amount;

    /**
     * 实付金额（单位：元 带正负号）
     */
    @ExcelColumn(value = 7, title = "实付金额")
    private String paymentAmount;

    /**
     * 剩余金额
     */
    @ExcelColumn(value = 8, title = "剩余金额")
    private String remainAmount;

    /**
     * 所属客户
     */
    @ExcelColumn(value = 9, title = "所属客户")
    private String custName;

    /**
     * 负责人（负责人/所属部门）
     */
    @ExcelColumn(value = 10, title = "负责人")
    private String responInfo;
    private String responName;
    private String responseDept;

    /**
     * 退款记录id
     */
    @ExcelColumn(value = 11, title = "交易编号")
    private String idStr;
    private Long id;

    /**
     * 订单类型 1:自动交易 2:手动补录
     */
    @ExcelColumn(value = 12, title = "订单类型")
    private String orderTypeStr;
    private Integer orderType;

    /**
     * 交易状态 {@link TransferStatusEnum}
     */
    @ExcelColumn(value = 13, title = "交易状态")
    private String tranStatusStr;
    private Integer tranStatus;

    /**
     * 失败原因
     */
    @ExcelColumn(value = 14, title = "失败原因")
    private String reason;

    /**
     * 扣除资金备注
     */
    @ExcelColumn(value = 15, title = "备注")
    private String deductFundRemark;

}
