package com.semple.manager.base.vo.req.tx;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class TxRebateInfoReqVo implements Serializable {


    private Integer pageIndex;

    private Integer pageSize;

    private Long corporateId;

    private String custId;

    private Long agentId;

    private Long industryClassId;

    private String effectiveStatus;

    private String rePointId;

    private List<String> effectiveStatusList;
}
