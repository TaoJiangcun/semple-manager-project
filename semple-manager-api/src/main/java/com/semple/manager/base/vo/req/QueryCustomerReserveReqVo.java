package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class QueryCustomerReserveReqVo implements Serializable {


    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    private String custId;

    private String reserveAcctName;

    private String mediumId;

    //1 截止到当前时间 2 指定时间
    private Integer exportType;


    //截止时间
    private String endTime;

    //公司id
    private Long corporateId;
}
