package com.semple.manager.data.vo.req;

import lombok.Data;

import java.io.Serializable;

@Data
public class AddAdvAcctReqVo implements Serializable {

    private String advId;

    private String acctType;

    private String advertiserSubject;

    private String advChannel;

    private String advBusiness;

    private String advMedium;

    private String advSupport;

    private String agentType;

    private String platform;

    private String accts;
}
