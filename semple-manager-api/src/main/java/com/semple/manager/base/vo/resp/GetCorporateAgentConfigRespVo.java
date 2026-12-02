package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class GetCorporateAgentConfigRespVo implements Serializable {


    private Long acctId;

    private String acctTypeClassName;

    private Long corporateId;

    private Long agentId;


    private String acctTypeName;

    private Long acctTypeId;
}
