package com.semple.manager.base.vo.req;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class QueryAdvSubjectConsumeReqVo {


    /**
     * 第几页
     */
    @NotNull(message = "pageIndex不可为空")
    private Integer pageIndex;

    /**
     * 每页条数
     */
    @NotNull(message = "pageSize不可为空")
    private Integer pageSize;

    //所属客户
    private String custId;

    //公司主体名称
    private String companyName;


    //是否关联合同 0 否 1 是
    private String isAssconciation;


    //比较类型 gt 大于 lt 小于 ge 大于等于 le 小于等于
    private String compareType;

    //打款率
    private BigDecimal payRate;

    //开始时间
    private String startDate;

    //结束时间
    private String endDate;

    //公司id
    private  Long corporateId;


    private String userId;
}
