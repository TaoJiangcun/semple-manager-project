package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/3/27 9:42
 * @description:
 */
@Data
public class ExportXhsFailReminderInfoDetailRecordVo {

    @ExcelColumn(value = 0, title = "触发时间")
    private String triggerTimeStr;

    @ExcelColumn(value = 1, title = "未达标主体")
    private String subjectName;

    @ExcelColumn(value = 2, title = "所属客户")
    private String custInfos;
    private List<String> custAndResponseList;

    @ExcelColumn(value = 3, title = "累计消耗")
    private String totalCostStr;
    private BigDecimal totalCost;

    @ExcelColumn(value = 4, title = "日均消耗")
    private String averageCostStr;
    private BigDecimal averageCost;
}
