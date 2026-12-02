package com.semple.manager.base.vo.resp;


import lombok.Data;

@Data
public class CustInfoRespVo {


    //所属客户id
    private String custId;

    //所属客户名称
    private String custName;

    //负责人名称
    private String responsName;
}
