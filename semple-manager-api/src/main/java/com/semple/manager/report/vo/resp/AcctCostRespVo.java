package com.semple.manager.report.vo.resp;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class AcctCostRespVo implements java.io.Serializable{


    private String id;


    private Integer rowNum;

    //账户总消耗
    private String acctTotalCost;

    //账户总消耗同比
    private String acctTotalCostYearonYear;

    //账户总消耗环比
    private String acctTotalCostMonthonMonth;


    private String userId;


    private String userName;
}
