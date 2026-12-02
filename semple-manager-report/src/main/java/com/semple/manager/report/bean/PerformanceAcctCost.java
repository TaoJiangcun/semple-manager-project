package com.semple.manager.report.bean;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName PerformanceDataOverview
 * @Description 业绩账户总消耗
 * @Author aofaming
 * @Date 2025/10/22 14:16
 * @Version 1.0
 */
@Data
public class PerformanceAcctCost extends BaseEntity{

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    //账户总消耗
    private BigDecimal acctTotalCost;

    //账户总消耗同比
    private BigDecimal acctTotalCostYearonyear;

    //账户总消耗环比
    private BigDecimal acctTotalCostMonthonmonth;


    //平台id
    private String platformId;

    //账户分类
    private String acctType;

    //用户id
    private String userId;

    //统计周期 yesterday,thisWeek,lastWeek,thisMonth,lastMonth
    private String periodType;


    //所属公司
    private Long corporateId;
}
