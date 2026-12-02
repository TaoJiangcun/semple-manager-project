package com.semple.manager.hotmaterialderive.bean.vo;


import lombok.Data;

@Data
public class AdvCostDataVo {

    private String acctType;


    private Long agentId;


    private String advertiserId;


    private String advertiserName;


    private String materialId;


    private String materialName;

    //公司id
    private Long corporateId;
}
