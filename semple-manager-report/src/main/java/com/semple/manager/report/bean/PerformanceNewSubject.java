package com.semple.manager.report.bean;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PerformanceNewSubject extends BaseEntity{


    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    //新开
    private Integer newSubjectCount;


    // 新开主体同比
    private BigDecimal newSubjectCountYearonyear;


    // 新开主体环比
    private BigDecimal newSubjectCountMonthonmonth;


    //平台id
    private String platformId;

    //账户分类
    private String acctType;

    //用户id
    private String userId;

    //统计周期 ，today,yesterday,thisWeek,lastWeek,thisMonth,lastMonth
    private String periodType;

    //所属公司
    private Long corporateId;
}
