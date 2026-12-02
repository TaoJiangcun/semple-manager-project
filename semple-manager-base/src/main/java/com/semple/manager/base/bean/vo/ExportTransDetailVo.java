package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName ExportTransDetailVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/9 18:51
 * @Version 1.0
 */
@Data
public class ExportTransDetailVo {

    @ExcelColumn(value = 0, title = "交易时间")
    private String tranTime;

    @ExcelColumn(value = 1, title = "交易类型")
    private String tranType;

    @ExcelColumn(value = 2, title = "广告账户ID")
    private String advertiserId;

    @ExcelColumn(value = 3, title = "广告账户名称")
    private String advertiserName;

    @ExcelColumn(value = 4, title = "实充金额")
    private BigDecimal amount;

    @ExcelColumn(value = 5, title = "返点政策")
    private BigDecimal rebatePolicy;

    @ExcelColumn(value = 6, title = "返点类型")
    private String rebateTypeName;

    @ExcelColumn(value = 7, title = "实付金额")
    private BigDecimal rebateAmount;


    @ExcelColumn(value = 8, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 9, title = "客户负责人")
    private String responsName;

    @ExcelColumn(value = 10, title = "资金账户名称")
    private String customerReserveName;
    @ExcelColumn(value = 11, title = "资金账户类型")
    private String customerReserveType;

    @ExcelColumn(value = 12, title = "代理商")
    private String agentName;

    @ExcelColumn(value = 13, title = "账户分类")
    private String acctTypeClassName;


    @ExcelColumn(value = 14, title = "行业分类")
    private String industryClassName;

    @ExcelColumn(value = 15, title = "系统标签")
    private String systemTagName;

    @ExcelColumn(value = 16, title = "交易编号")
    private String transNo;

    @ExcelColumn(value = 17, title = "关联充值记录")
    private String tranOutId;
}
