package com.semple.manager.report.vo;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class BatchInsertDailyConsumptionReportVo implements java.io.Serializable {



    /**
     * 日期 (yyyy-MM-dd)
     */
    private String dateStr;

    /**
     * 客户主体名称
     */
    private String custSubjectName;

    /**
     * 客户主体ID
     */
    private String custSubjectId;

    /**
     * 一级行业
     */
    private String primaryIndustry;

    /**
     * 二级行业
     */
    private String secondIndustry;

    /**
     * 竞价广告流水
     */
    private String adRevenue;
}
