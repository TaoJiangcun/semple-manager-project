package com.semple.manager.hotmaterialderive.resp.vo;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class QueryMaterialRespVo implements java.io.Serializable{


    private Long id;

    private String advertiserId;

    private String materialId;

    private String materialName;

    private String videoId;

    private Long attributionConvertCnt;

    private BigDecimal attributionConvertRate;

    private String acctType;

    private Long agentId;

    private Long clickCnt;

    private BigDecimal statCost;

    private BigDecimal ctr;

    private BigDecimal roi;

    private Boolean isDerived;

    private Integer deriveCount;

    private String videoUrl;

    private String posterUrl;

    private String fileName;

    private String format;
}
