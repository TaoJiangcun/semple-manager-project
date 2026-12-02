package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/7/21 17:09
 * @description: 新二代巨量明细导出
 */
@Data
public class ExportNewSecondaryOrderByOceanDetailRecordVo {

    @ExcelColumn(value = 0, title = "交易编号")
    private String tranId;

    @ExcelColumn(value = 1, title = "交易时间")
    private String tranTime;

    @ExcelColumn(value = 2, title = "交易类型")
    private String tranType;

    @ExcelColumn(value = 3, title = "广告账户")
    private String advertiserName;

    @ExcelColumn(value = 4, title = "账户ID")
    private String advertiserId;

    @ExcelColumn(value = 5, title = "交易金额")
    private String amountStr;

    @ExcelColumn(value = 6, title = "资金账户名称")
    private String customerReserveName;

    @ExcelColumn(value = 7, title = "资金账户类型")
    private String customerReserveType;

    @ExcelColumn(value = 8, title = "客户前返")
    private String rebatePolicyStr;

    @ExcelColumn(value = 9, title = "客户前返类型")
    private String rebateTypeName;

    @ExcelColumn(value = 10, title = "客户前返实付")
    private String rebateAmountStr;

    @ExcelColumn(value = 11, title = "转换比例")
    private String profitCoefficient;

    @ExcelColumn(value = 12, title = "转换金额")
    private String convertAmount;

    @ExcelColumn(value = 13,title = "代理商前返")
    private String agentRebatePolicy;

    @ExcelColumn(value = 14,title = "代理商前返类型")
    private String agentRebateTypeName;

    @ExcelColumn(value = 15,title = "代理商前返实付")
    private String agentRebateAmount;

    @ExcelColumn(value = 16, title = "前返利润")
    private String previousProfitAmount;

    @ExcelColumn(value = 17, title = "客户后返")
    private String custRebateAfterPolicy;

    @ExcelColumn(value = 18, title = "客户后返类型")
    private String rebateAfterTypeName;

    @ExcelColumn(value = 19, title = "客户后返金额")
    private String custRebateAfterAmount;

    @ExcelColumn(value = 20, title = "税点")
    private String taxPoint;

    @ExcelColumn(value = 21, title = "税后金额")
    private String afterTaxAmount;

    @ExcelColumn(value = 22, title = "代理商后返")
    private String agentRebateAfterPolicy;

    @ExcelColumn(value = 23, title = "代理商返点类型")
    private String agentRebateAfterTypeName;

    @ExcelColumn(value = 24, title = "代理商后返金额")
    private String agentRebateAfterAmount;

    @ExcelColumn(value = 25, title = "后返利润")
    private String afterProfitAmount;

    @ExcelColumn(value = 26, title = "代理商利润")
    private String agentProfit;

    @ExcelColumn(value = 27, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 28, title = "客户负责人")
    private String responsName;

    @ExcelColumn(value = 29, title = "商务")
    private String businessName;

    @ExcelColumn(value = 30, title = "代理商")
    private String agentName;

    @ExcelColumn(value = 31, title = "账户分类")
    private String acctTypeClassName;

    @ExcelColumn(value = 32, title = "行业分类")
    private String industryClassName;

    @ExcelColumn(value = 33, title = "系统标签")
    private String systemTagName;

    @ExcelColumn(value = 34, title = "关联充值记录")
    private String tranOutId;
}
