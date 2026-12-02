package com.semple.manager.common.entity;

import com.semple.manager.utils.annotation.ExcelColumn;

import java.io.Serializable;

/**
 * @ClassName: reportDownloadBean
 * @Description: 报表下载
 * @Author: qinjing
 * @Date:2024/4/9 11:37
 * @Version: 1.0
 */
public class ReportDownloadBean implements Serializable {

    @ExcelColumn(value = 0, title = "主键id")
    private Double id;
    @ExcelColumn(value = 0, title = "账户ID")
    private Double advertiserId;
    @ExcelColumn(value = 0, title = "消耗")
    private Double statCost;
    @ExcelColumn(value = 0, title = "消耗百分比")
    private Double statCostPercentage;
    @ExcelColumn(value = 0, title = "展示次数")
    private Double showCnt;
    @ExcelColumn(value = 0, title = "展示次数百分比")
    private Double showCntPercentage;
    @ExcelColumn(value = 0, title = "平均千次展现费用")
    private Double cpmPlatform;
    @ExcelColumn(value = 0, title = "平均千次展现费用百分比")
    private Double cpmPlatformPercentage;
    @ExcelColumn(value = 0, title = "点击次数")
    private Double clickCnt;
    @ExcelColumn(value = 0, title = "点击次数百分比")
    private Double clickCntPercentage;
    @ExcelColumn(value = 0, title = "点击率")
    private Double ctr;
    @ExcelColumn(value = 0, title = "点击率百分比")
    private Double ctrPercentage;
    @ExcelColumn(value = 0, title = "平均点击单价")
    private Double cpcPlatform;
    @ExcelColumn(value = 0, title = "平均点击单价百分比")
    private Double cpcPlatformPercentage;
    @ExcelColumn(value = 0, title = "转化数")
    private Double convertCnt;
    @ExcelColumn(value = 0, title = "转化数百分比")
    private Double convertCntPercentage;
    @ExcelColumn(value = 0, title = "平均转化成本")
    private Double conversionCost;
    @ExcelColumn(value = 0, title = "平均转化成本百分比")
    private Double conversionCostPercentage;
    @ExcelColumn(value = 0, title = "转化率")
    private Double conversionRate;
    @ExcelColumn(value = 0, title = "转化率百分比")
    private Double conversionRatePercentage;
    @ExcelColumn(value = 0, title = "深度转化数")
    private Double deepConvertCnt;
    @ExcelColumn(value = 0, title = "深度转化数百分比")
    private Double deepConvertCntPercentage;
    @ExcelColumn(value = 0, title = "深度转化成本")
    private Double deepConvertCost;
    @ExcelColumn(value = 0, title = "深度转化成本百分比")
    private Double deepConvertCostPercentage;
    @ExcelColumn(value = 0, title = "深度转化率")
    private Double deepConvertRate;
    @ExcelColumn(value = 0, title = "深度转化率百分比")
    private Double deepConvertRatePercentage;
}
