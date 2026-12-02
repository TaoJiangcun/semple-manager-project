package com.semple.manager.base.bean.xhs.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年09月16日 11:14
 * @description
 */
@Data
public class ExportXhsDailyConsumptionSubjectRecordVo {
    @ExcelColumn(value = 0, title = "日期")
    private String dateStr;
    @ExcelColumn(value = 1, title = "有消耗主体数")
    private BigDecimal totalSubjectNum;
}
