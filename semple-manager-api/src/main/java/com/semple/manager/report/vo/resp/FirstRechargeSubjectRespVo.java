package com.semple.manager.report.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;


@Data
public class FirstRechargeSubjectRespVo  {


    private String id;

    private Integer rowNum;

    //首充客户主体数
    private Integer firtRechargeSubjectCount;


    //首充客户主体同比
    private String firtRechargeSubjectCountYearonYear;


    //首充客户主体环比
    private String firtRechargeSubjectCountMonthonMonth;


    private String userId;

    private String userName;
}
