package com.semple.manager.base.bean.xhs.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/6/20 11:29
 * @description: 导出巨量广告账户消耗
 */
@Data
public class ExportXhsConsumeReportRecordVo {

    @ExcelColumn(value = 0, title = "时间")
    private String dateStr;

    @ExcelColumn(value = 1, title = "子账户名称")
    private String subAdvertiserName;

    @ExcelColumn(value = 2, title = "子账户ID")
    private String subAdvertiserId;

    @ExcelColumn(value = 3, title = "投放账号ID")
    private String campaignAccountId;

    @ExcelColumn(value = 4, title = "主体名称")
    private String openSubject;

    @ExcelColumn(value = 5, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 6, title = "客户负责人")
    private String responsStr;
    @ExcelColumn(value = 7, title = "客户类型")
    private String  custTypeName;

    @ExcelColumn(value = 8, title = "商务")
    private String businessName;
    @ExcelColumn(value = 9, title = "运营类型")
    private String operationTypeDesc;
    @ExcelColumn(value = 10, title = "总消耗")
    private String fee;

}
