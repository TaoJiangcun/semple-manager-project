package com.semple.manager.out.vo.req;


import lombok.Data;

import java.util.List;

@Data
public class QueryCanTransferReqVo {

    private String acctTypeClassName;

    private String authOwner;


    private Long agentId;


    private Long accountId;


    private List<Long> targetAccountIdList;


    private String transferDirection;


    private int retryCount;

}
