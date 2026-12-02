package com.semple.manager.base.vo.req.xhs;


import lombok.Data;

import java.util.List;

@Data
public class XhsRebateInfoReqVo implements java.io.Serializable {

    private Integer pageIndex;

    private Integer pageSize;

    private Long corporateId;

    private String custId;

    private Long rePointId;

    private String subAdvertiser;

    private String effectiveStatus;


    List<String> effectiveStatusList;
}
