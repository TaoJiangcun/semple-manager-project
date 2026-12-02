package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class AcctTypeInfoRespVo implements Serializable {


    private Long id;


    private String acctTypeClassName;


    private String acctTypeName;

    private String acctClassTypeId;


    private String acctId;


    private String agentName;
}
