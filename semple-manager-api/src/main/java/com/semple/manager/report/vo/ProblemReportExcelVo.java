package com.semple.manager.report.vo;


import lombok.Data;

@Data
public class ProblemReportExcelVo implements java.io.Serializable{


    /**文件名称**/
    private String fileName;

    /**报表名称**/
    private String reportType;

    /**日期**/
    private String dateStr;

    /**下载地址**/
    private String downloadUrl;
}
