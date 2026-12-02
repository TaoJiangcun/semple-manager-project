package com.semple.manager.base.vo.req;

import lombok.Data;
import java.util.List;

@Data
public class QueryRebateInforReqVo {

    private Integer pageIndex;

    private Integer pageSize;

    private Long custId;

    private Long agentId;

    private Long acctTypeId;

    private Long acctTypeRuleId;

    private Long industryClassId;

    private Long systemTagId;

    private String effectiveStatus;

    private String rePointId;


    private Long corporateId;


    private List<String> effectiveStatusList;
}
