package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;

/**
 * @ClassName GetAdvertiserInfoRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/22 17:37
 * @Version 1.0
 */
@Data
public class GetAdvertiserInfoRespVo implements Serializable {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    //所属客户
    private String custId;

    //账户名称
    private String advertiserName;

    //账户主体
    private String advertiserSubject;

    //账户id
    private String advertiserId;

    private Long corporateId;

    //运营平台
    private String plaftormId;

    //运营平台名称
    private String platformName;

    //代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    //代理商名称
    private String agentName;

    //代理商类型 1，一级代理商 2，二级代理商
    private Integer agentType;

    //锚定账户
    private Long fixedAcctId;

    //锚定账户
    private String fixedAcctName;

    //账户类型id
    private Long acctTypeId;

    //账户类型名称
    private String acctTypeClassName;

    //账户分类名称
    private String acctTypeName;

    //账户id
    private String acctId;

    //系统标签id
    private Long systemTagId;

    //系统标签名称
    private String systemTagName;

    //distribution_mode_id
    private Long distributionModeId;

    //一级分类
    private Long firstIndustryId;

    //二级分类
    private Long secondIndustryId;

    //行业分类
    private String industryTypeName;

    //行业分类id
    private Long industryTypeId;

    //账户状态 1，启用 2，禁用
    private Integer acctStatus;

    //代理商负责人id
    private String agentResponId;

}
