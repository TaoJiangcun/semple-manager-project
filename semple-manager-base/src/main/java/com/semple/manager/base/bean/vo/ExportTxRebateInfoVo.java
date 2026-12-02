package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExportTxRebateInfoVo {

    @ExcelColumn(value = 0, title = "ID")
    private String id;


    @ExcelColumn(value = 1, title = "所属客户")
    private String custName;

    // 生效时间
    @ExcelColumn(value = 2, title = "生效时间")
    private String effectiveTime;

    // 返点类型名
    @ExcelColumn(value = 3, title = "返点类型")
    private String rebateTypeDesc;

    @ExcelColumn(value = 4, title = "对公政策")
    private BigDecimal publicPolicy;


    @ExcelColumn(value = 5, title = "对私政策")
    private BigDecimal privatePolicy;


    // 对公后返
    @ExcelColumn(value = 6, title = "对公后返")
    private BigDecimal publicAfter;


    @ExcelColumn(value = 7, title = "对私后返")
    private BigDecimal privateAfter;

    @ExcelColumn(value = 8, title = "代理商")
    private String agentName;

    // 结束时间
    @ExcelColumn(value = 9, title = "行业分类")
    private String industryClassName;


    @ExcelColumn(value = 10, title = "创建人")
    private String createName;
}
