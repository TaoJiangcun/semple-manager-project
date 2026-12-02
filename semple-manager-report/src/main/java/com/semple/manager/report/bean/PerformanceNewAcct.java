package com.semple.manager.report.bean;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PerformanceNewAcct extends BaseEntity{


    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    //新开账户
    private Integer newAcctCount;


    //新开账户同比
    private BigDecimal newAcctCountYearonyear;

    //新开账户环比
    private BigDecimal newAcctCountMonthonmonth;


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
