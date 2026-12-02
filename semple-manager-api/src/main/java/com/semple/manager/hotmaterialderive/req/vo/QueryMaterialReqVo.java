package com.semple.manager.hotmaterialderive.req.vo;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class QueryMaterialReqVo implements java.io.Serializable{


    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    private String advertiserId;

    private String materialId;

    private Long attributionConvertCnt;

    private Integer attributionConvertCntCmpType;

    private BigDecimal statCost;

    private Integer statCostCmpType;

    private Long clickCnt;

    private Integer clickCntCmpType;

    private Long agentId;

    private Integer deriveType;


    private Long corporateId;
}
