package com.semple.manager.report.vo;

import lombok.Data;

import java.util.List;

@Data
public class ProblemReportVo implements java.io.Serializable {

    /**报表名称**/
    private String reportType;

    /**日期列表**/
    private List<String> dateList;
}
