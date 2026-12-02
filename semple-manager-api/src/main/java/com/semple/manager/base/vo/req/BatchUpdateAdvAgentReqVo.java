package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;

/***
 * 批量转户账户参数
 */
@Data
public class BatchUpdateAdvAgentReqVo implements Serializable {


    private String accts;

    //代理商
    private Long agentId;

    //账户类型
    private Long acctTypeId;


    //系统标签
    private Long systemTagId;


    //投放方式
    private Long distributionModeId;

    //一级行业id
    private Long firstIndustryId;

    //二级行业id
    private Long secondIndustryId;
}
