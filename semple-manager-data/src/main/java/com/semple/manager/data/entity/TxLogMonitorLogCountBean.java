package com.semple.manager.data.entity;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;

@Data
public class TxLogMonitorLogCountBean implements Serializable {


    //操作对象Id
    @ExcelColumn(value = 0, title = "广告账户ID")
    private String advId;


    @ExcelColumn(value = 1, title = "开始时间")
    private String startTime;


    @ExcelColumn(value = 2, title = "结束时间")
    private String endTime;

    //操作对象类型
    @ExcelColumn(value = 1, title = "我司一站式操作数")
    private Integer companyCount;

    //操作前后内容
    @ExcelColumn(value = 2, title = "客户操作数")
    private Integer custCount;

    //操作时间
    @ExcelColumn(value = 3, title = "开发者操作数")
    private Integer apiCount;

    //操作人
    @ExcelColumn(value = 4, title = "总操作数")
    private Integer totalCount;

    //操作IP
    @ExcelColumn(value = 5, title = "本月我司一站式操作数")
    private Integer monthCompanyCount;


    //操作IP
    @ExcelColumn(value = 6, title = "本月客户操作数")
    private Integer monthCustCount;


    //操作IP
    @ExcelColumn(value = 7, title = "本月开发者操作数")
    private Integer monthApiCount;

    //操作IP
    @ExcelColumn(value = 8, title = "本月总操作数")
    private Integer monthTotalCount;
}
