package com.semple.manager.report.vo.resp;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class NewSubjectRespVo implements java.io.Serializable{


    private String id;

    private Integer rowNum;

    //新开
    private Integer newSubjectCount;


    // 新开主体同比
    private String newSubjectCountYearonYear;


    // 新开主体环比
    private String newSubjectCountMonthonMonth;


    //用户id
    private String userId;


    private String userName;
}
