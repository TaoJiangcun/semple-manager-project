package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName ExportTransRecordVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/9 17:00
 * @Version 1.0
 */
@Data
public class ExportTransRecordVo {

    @ExcelColumn(value = 0, title = "交易时间")
    private String tranTime;

    @ExcelColumn(value = 1, title = "交易类型")
    private String tranType;

    @ExcelColumn(value = 2, title = "转出账户")
    private String tranOutAdvName;

    @ExcelColumn(value = 3, title = "转出账户ID")
    private String tranOutAdvId;

    @ExcelColumn(value = 4, title = "转入账户")
    private String tranInAdvName;

    @ExcelColumn(value = 5, title = "转入账户ID")
    private String tranInAdvId;

    @ExcelColumn(value = 6, title = "发起金额")
    private BigDecimal amount;

    @ExcelColumn(value = 7, title = "实充金额")
    private BigDecimal truthAmount;

    @ExcelColumn(value = 8, title = "实付金额")
    private BigDecimal rebateAmount;

    @ExcelColumn(value = 9, title = "剩余金额")
    private BigDecimal remainAmount;


    @ExcelColumn(value = 10, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 11, title = "负责人")
    private String responsName;

    @ExcelColumn(value = 12, title = "账户分类")
    private String acctTypeClassName;

    @ExcelColumn(value = 13, title = "账户分类ID")
    private String acctId;

    @ExcelColumn(value = 14, title = "交易编号")
    private String transNo;

    @ExcelColumn(value = 15, title = "交易凭证")
    private String tranVoucher;

    @ExcelColumn(value = 16, title = "交易状态")
    private String tranStatusStr;

    private Integer tranStatus;

    @ExcelColumn(value = 17, title = "订单类型")
    private String orderTypeStr;

    @ExcelColumn(value = 18, title = "备注")
    private String deductFundRemark;
}
