package com.semple.manager.base.vo.req;

import lombok.Data;

import java.util.List;

@Data
public class QueryRebateSecondInfoReqVo {

    private Integer pageIndex;

    private Integer pageSize;

    private Long agentId;

    private Long acctTypeId;

    private Long acctTypeRuleId;

    private Long industryClassId;

    private Long systemTagId;

    private String effectiveStatus;

    private String id;


    private Long corporateId;


    private List<String> effectiveStatusList;
}
