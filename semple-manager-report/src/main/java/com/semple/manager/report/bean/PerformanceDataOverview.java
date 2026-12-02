package com.semple.manager.report.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName PerformanceDataOverview
 * @Description 业绩数据概览
 * @Author aofaming
 * @Date 2025/10/22 14:16
 * @Version 1.0
 */
@Data
public class PerformanceDataOverview extends BaseEntity {


    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    //新开主体数
    private Integer newSubjectCount;

    //上一周期新开主体数
    private Integer lastPeriodNewSubjectCount;

    //新开主体数环比
    private BigDecimal newSubjectCountMonthonmonth;

    //新开账户数
    private Integer newAcctCount;

    //上一周期新开账户数
    private Integer lastPeriodNewAcctCount;

    //新开账户数环比
    private BigDecimal newAcctCountMonthonmonth;

    //新增商机数
    private Integer newBusinessOppCount;

    //上一周期新增商机数
    private Integer lastPeriodNewBusinessOppCount;

    //新增商机数环比
    private BigDecimal newBusinessOppCountMonthonmonth;

    //首充主体数
    private Integer firtRechargeSubjectCount;

    //上一周期首充主体数
    private Integer lastPeriodFirtRechargeSubjectCount;

    //上一周期首充主体环比
    private BigDecimal firtRechargeSubjectCountMonthonmonth;

    //账户总消耗
    private BigDecimal acctTotalCost;

    //上一周期账户总消耗
    private BigDecimal lastPeriodAcctTotalCost;

    //账户总消耗环比
    private BigDecimal acctTotalCostMonthonmonth;

    //平台id
    private String platformId;

    //用户id
    private String userId;

    //统计周期 ，today,yesterday,thisWeek,thisMonth
    private String periodType;

    //所属公司
    private Long corporateId;
}
