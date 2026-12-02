package com.semple.manager.report.vo.resp;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class NewAcctRespVo implements java.io.Serializable {


    private String id;

    private Integer rowNum;

    //新开账户
    private Integer newAcctCount;


    //新开账户同比
    private String newAcctCountYearonyear;

    //新开账户环比
    private String newAcctCountMonthonMonth;

    //用户id
    private String userId;


    private String userName;
}
