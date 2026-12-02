package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/6/20 11:29
 * @description: 导出巨量广告账户消耗
 */
@Data
public class ExportOceanConsumeReportRecordVo {

    @ExcelColumn(value = 0, title = "时间")
    private String dateStr;

    @ExcelColumn(value = 1, title = "账户名称")
    private String advertiserName;

    @ExcelColumn(value = 2, title = "账户ID")
    private String advertiserIdStr;

    @ExcelColumn(value = 3, title = "公司名称")
    private String companyName;

    @ExcelColumn(value = 4, title = "公司ID")
    private String companyIdStr;

    @ExcelColumn(value = 5, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 6, title = "客户负责人")
    private String responsStr;

    @ExcelColumn(value = 7, title = "商务")
    private String businessName;

    @ExcelColumn(value = 8, title = "一级行业")
    private String firstIndustry;

    @ExcelColumn(value = 9, title = "二级行业")
    private String secondIndustry;

    @ExcelColumn(value = 10, title = "代理商名称")
    private String agentName;

    @ExcelColumn(value = 11, title = "账户分类")
    private String acctName;

    @ExcelColumn(value = 12, title = "系统标签")
    private String systemTagName;

    @ExcelColumn(value = 13, title = "总消耗")
    private String costStr;

    @ExcelColumn(value = 14, title = "赠款消耗")
    private String grantCostStr;

    @ExcelColumn(value = 15, title = "非赠款消耗")
    private String noGrantCostStr;

//    @ExcelColumn(value = 12, title = "后返金额")
//    private String refundAmountStr;
}
