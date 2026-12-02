package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AdvAcctTransferReqVo
 * @Description 广告账户转户请求vo
 * @Author aofaming
 * @Date 2026/1/7 14:41
 * @Version 1.0
 */
@Data
public class AdvAcctUpdateAgentReqVo implements Serializable {


    @NotNull(message = "账户id不能为空")
    private Long id;

    private String plaftormId;

    //所属客户id
    private String custId;

    //账户名称
    private String advertiserName;

    //账户主体
    private String advertiserSubject;

    //广告账户
    private Long advertiserId;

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
