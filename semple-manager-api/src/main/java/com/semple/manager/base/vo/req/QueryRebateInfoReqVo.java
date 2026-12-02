package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName QueryRebateInfoReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/30 11:10
 * @Version 1.0
 */
@Data
public class QueryRebateInfoReqVo implements Serializable {

    private Long advertiserId;

    private String custId;

    private Long agentId;

    private Long acctTypeId;

    private Long systemTagId;

    private Long industryTypeId;

    private Long distributionModeId;

    //一级分类
    private Long firstIndustryId;

    //二级分类
    private Long secondIndustryId;
}
