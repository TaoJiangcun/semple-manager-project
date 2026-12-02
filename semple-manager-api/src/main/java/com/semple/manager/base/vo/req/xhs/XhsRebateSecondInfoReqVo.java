package com.semple.manager.base.vo.req.xhs;


import lombok.Data;

import java.util.List;

@Data
public class XhsRebateSecondInfoReqVo implements java.io.Serializable {

    private Integer pageIndex;

    private Integer pageSize;

    private Long corporateId;

    private Long agentId;

    private Long rePointId;

    private String subAdvertiser;

    private String effectiveStatus;


    List<String> effectiveStatusList;
}
