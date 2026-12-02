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
public class XhsAdLogMonitorLogCountBean implements Serializable {


    //操作对象Id
    @ExcelColumn(value = 0, title = "广告账户ID")
    private String advId;


    @ExcelColumn(value = 1, title = "开始时间")
    private String startTime;


    @ExcelColumn(value = 2, title = "结束时间")
    private String endTime;

    //操作对象名称
    @ExcelColumn(value = 3, title = "广告账户主体")
    private String advertiserSubject;

    //操作内容
    @ExcelColumn(value = 4, title = "渠道")
    private String advChannel;


    //操作对象类型
    @ExcelColumn(value = 5, title = "我司IP操作数")
    private Integer yesterdaySysIpCount;

    //操作前后内容
    @ExcelColumn(value = 6, title = "非我司IP操作数")
    private Integer yesterdayCustIpCount;

    //操作时间
    @ExcelColumn(value = 7, title = "本月我司IP累计操作数")
    private Integer monthSysIpCount;

    //操作人
    @ExcelColumn(value = 8, title = "本月非我司IP累计操作数")
    private Integer monthCustIpCount;


    @ExcelColumn(value = 9, title = "我司一站式操作数")
    private Integer yesterdayOurCompanyCount;

    //操作人
    @ExcelColumn(value = 10, title = "非我司一站式操作数")
    private Integer yesterdayNotOurCompanyCount;


    @ExcelColumn(value = 11, title = "本月我司一站式操作数")
    private Integer monthOurCompanyCount;

    //操作人
    @ExcelColumn(value = 12, title = "本月非我司一站式操作数")
    private Integer monthNotOurCompanyCount;

    //操作IP
    @ExcelColumn(value = 13, title = "商务")
    private String advBusiness;


    //操作IP
    @ExcelColumn(value = 14, title = "媒介/助理")
    private String advMedium;


    //操作IP
    @ExcelColumn(value = 15, title = "媒介/支持")
    private String advSupport;

    //操作IP
    @ExcelColumn(value = 16, title = "错误IP及次数")
    private String yesterdayErrorIpAndCount;
}
