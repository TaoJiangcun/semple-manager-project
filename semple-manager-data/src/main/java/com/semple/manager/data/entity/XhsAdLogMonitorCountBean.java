package com.semple.manager.data.entity;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName OceanQianchuanLogBean
 * @Description 操作日志查询返回实体bean
 * @Author aofaming
 * @Date 2024/3/14 9:55
 * @Version 1.0
 */
@Data
public class XhsAdLogMonitorCountBean implements Serializable {


    //操作对象Id
    @ExcelColumn(value = 0, title = "广告账户ID")
    private String advId;

    //操作对象名称
    @ExcelColumn(value = 1, title = "广告账户主体")
    private String advertiserSubject;

    //操作内容
    @ExcelColumn(value = 2, title = "渠道")
    private String advChannel;

    //操作对象类型
    @ExcelColumn(value = 3, title = "昨日我司IP操作数")
    private Long yesterdaySysIpCount;

    //操作前后内容
    @ExcelColumn(value = 4, title = "昨日非我司IP操作数")
    private Long yesterdayCustIpCount;

    //操作时间
    @ExcelColumn(value = 5, title = "本月我司IP累计操作数")
    private Long monthSysIpCount;

    //操作人
    @ExcelColumn(value = 6, title = "本月非我司IP累计操作数")
    private Long monthCustIpCount;


    @ExcelColumn(value = 7, title = "我司一站式操作数")
    private Long yesterdayOurCompanyCount;

    //操作人
    @ExcelColumn(value = 8, title = "非我司一站式操作数")
    private Long yesterdayNotOurCompanyCount;


    @ExcelColumn(value = 9, title = "本月我司一站式操作数")
    private Long monthOurCompanyCount;

    //操作人
    @ExcelColumn(value = 10, title = "本月非我司一站式操作数")
    private Long monthNotOurCompanyCount;

    //操作IP
    @ExcelColumn(value = 11, title = "商务")
    private String advBusiness;


    //操作IP
    @ExcelColumn(value = 12, title = "媒介/助理")
    private String advMedium;


    //操作IP
    @ExcelColumn(value = 13, title = "媒介/助理")
    private String advSupport;

    //操作IP
    @ExcelColumn(value = 14, title = "昨日错误IP及次数")
    private String yesterdayErrorIpAndCount;
}
