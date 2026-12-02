package com.semple.manager.base.bean.xhs.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年09月16日 10:53
 * @description
 */
@Data
public class ExportXhsAveragePointRecordVo {
    @ExcelColumn(value = 0, title = "日期")
    private String dateStr;
    @ExcelColumn(value = 1, title = "平均点位数")
    private BigDecimal averagePoint;
}
