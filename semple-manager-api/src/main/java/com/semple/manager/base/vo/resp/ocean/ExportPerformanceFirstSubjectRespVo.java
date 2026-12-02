package com.semple.manager.base.vo.resp.ocean;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/1/28 11:49
 * @description: 首充客户排行导出
 */
@Data
public class ExportPerformanceFirstSubjectRespVo {

    @ExcelColumn(title = "排名", value = 1)
    private String rank;

    @ExcelColumn(title = "员工名称", value = 2)
    private String userName;

    @ExcelColumn(title = "首充客户数", value = 3)
    private String num;

    @ExcelColumn(title = "同比", value = 4)
    private String onYear;

    @ExcelColumn(title = "环比", value = 5)
    private String sequential;
}
