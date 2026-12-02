package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class VideoMaterialAuditRespVo implements Serializable {


    private static final long serialVersionUID = 1L;

    private Long id;


    private Long agentId;


    private Long acctTypeId;

    private String agentName;

    private String videoName;

    private String videoUrl;


    private String url;

    private String videoId;

    private String posterUrl;

    private Integer auditCount;

    private String uploaderName;

    private String uploadTime;
}
