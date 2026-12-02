package com.semple.manager.report.vo.resp;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class PerformDataOverviewRespVo implements java.io.Serializable{


    private String id;

    //新开主体数
    private Integer newSubjectCount;

    //上一周期新开主体数
    private Integer lastPeriodNewSubjectCount;

    //新开主体数环比
    private BigDecimal newSubjectCountMonthonMonth;

    //新开账户数
    private Integer newAcctCount;

    //上一周期新开账户数
    private Integer lastPeriodNewAcctCount;

    //新开账户数环比
    private BigDecimal newAcctCountMonthonMonth;

    //新增商机数
    private Integer newBusinessOppCount;

    //上一周期新增商机数
    private Integer lastPeriodNewBusinessOppCount;

    //新增商机数环比
    private BigDecimal newBusinessOppCountMonthonMonth;

    //首充主体数
    private Integer firtRechargeSubjectCount;

    //上一周期首充主体数
    private Integer lastPeriodfirtRechargeSubjectCount;

    //上一周期首充主体环比
    private BigDecimal firtRechargeSubjectCountMonthonMonth;

    //账户总消耗
    private BigDecimal acctTotalCost;

    //上一周期账户总消耗
    private BigDecimal lastPeriodAcctTotalCost;

    //账户总消耗环比
    private BigDecimal acctTotalCostMonthonMonth;
}
