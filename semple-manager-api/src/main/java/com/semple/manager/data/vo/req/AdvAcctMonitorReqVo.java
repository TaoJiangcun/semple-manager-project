package com.semple.manager.data.vo.req;

import lombok.Data;

import java.io.Serializable;


@Data
public class AdvAcctMonitorReqVo implements Serializable {


    private String advId;

    private Long taskId;

    private String addType;

    private String advertiserSubject;


    private String advChannel;


    private String advBusiness;


    private String advMedium;


    private String advSupport;

    private String addTime;

    private String acctType;

    private String agentType;
}
