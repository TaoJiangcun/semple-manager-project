package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExportCustomerBillVo {


    @ExcelColumn(value = 0, title = "交易时间")
    private String tranTime;

    @ExcelColumn(value = 1, title = "交易内容")
    private String tranContent;

    @ExcelColumn(value = 2, title = "转出账户ID")
    private String tranOutId;

    @ExcelColumn(value = 3, title = "转出账户名称")
    private String tranOutName;

    @ExcelColumn(value = 4, title = "转入账户ID")
    private String tranInId;

    @ExcelColumn(value = 5, title = "转入账户名称")
    private String tranInName;

    @ExcelColumn(value = 6, title = "交易金额")
    private BigDecimal tranAmount;

    @ExcelColumn(value = 7, title = "实付")
    private BigDecimal truthAmount;

    @ExcelColumn(value = 8, title = "剩余金额")
    private BigDecimal remainAmount;

    @ExcelColumn(value = 9, title = "所属客户")
    private String custName;


    @ExcelColumn(value = 10, title = "负责人")
    private String responsName;

    //资金账户名称
    @ExcelColumn(value = 11, title = "资金账户")
    private String reserveFundName;

    @ExcelColumn(value = 12, title = "交易编号")
    private String tranNo;
}
