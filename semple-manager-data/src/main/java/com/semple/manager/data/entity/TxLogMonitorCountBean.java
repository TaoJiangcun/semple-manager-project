package com.semple.manager.data.entity;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;

@Data
public class TxLogMonitorCountBean implements Serializable {


    //操作对象Id
    @ExcelColumn(value = 0, title = "广告账户ID")
    private String advId;


    //操作对象类型
    @ExcelColumn(value = 1, title = "昨日我司一站式操作数")
    private Long yesterdayCompanyCount;

    //操作前后内容
    @ExcelColumn(value = 2, title = "昨日客户操作数")
    private Long yesterdayCustCount;

    //操作时间
    @ExcelColumn(value = 3, title = "昨日开发者操作数")
    private Long yesterdayApiCount;

    //操作人
    @ExcelColumn(value = 4, title = "昨日总操作数")
    private Long yesterdayTotalCount;

    //操作IP
    @ExcelColumn(value = 5, title = "本月我司一站式操作数")
    private Long monthCompanyCount;


    //操作IP
    @ExcelColumn(value = 6, title = "本月客户操作数")
    private Long monthCustCount;


    //操作IP
    @ExcelColumn(value = 7, title = "本月开发者操作数")
    private Long monthApiCount;

    //操作IP
    @ExcelColumn(value = 8, title = "本月总操作数")
    private Long monthTotalCount;
}
