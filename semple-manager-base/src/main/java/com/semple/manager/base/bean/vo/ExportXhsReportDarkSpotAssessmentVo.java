package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/2/27 16:26
 * @description:
 */
@Data
public class ExportXhsReportDarkSpotAssessmentVo {

    @ExcelColumn(value = 0, title = "赛道")
    private String industryTypeName;

    @ExcelColumn(value = 1, title = "行业属性")
    private String industryAttributeName;

    @ExcelColumn(value = 2, title = "指标完成")
    private String data7;

    @ExcelColumn(value = 3, title = "双月绑定spu赛道行业竞价消耗")
    private String data1;

    @ExcelColumn(value = 4, title = "双月赛道行业竞价消耗")
    private String data2;

    @ExcelColumn(value = 5, title = "重点行业业绩（双月≥50万）")
    private String data3;

    @ExcelColumn(value = 6, title = "其他行业业绩（双月≥30万）")
    private String data4;

    @ExcelColumn(value = 7, title = "指标完成")
    private String data8;

    @ExcelColumn(value = 8, title = "上双月且本双月总消耗均≥18万客户数")
    private String data5;

    @ExcelColumn(value = 9, title = "上双月总消耗均≥18万客户数")
    private String data6;
}
