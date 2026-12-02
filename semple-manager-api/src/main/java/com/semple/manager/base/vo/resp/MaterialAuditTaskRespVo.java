package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class MaterialAuditTaskRespVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String videoName;

    private String videoId;

    private String videoUrl;

    private String url;

    private Long objectId;

    private String posterUrl;

    private Long advertiserId;

    private String advertiserSubject;

    private String platform;

    private Long agentId;

    private Long acctTypeId;

    private String auditStatus;

    private String reasonText;

    private String operator;

    private String operateTime;
}
