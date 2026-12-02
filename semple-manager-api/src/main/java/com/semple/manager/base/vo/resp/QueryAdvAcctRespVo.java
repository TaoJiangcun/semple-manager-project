package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName QueryAdvAcctRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/2 15:54
 * @Version 1.0
 */
@Data
public class QueryAdvAcctRespVo implements Serializable {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //客户id
    private String custId;
    //客户名称
    private String custName;

    //客户负责人ID
    @JsonIgnore
    private String responsId;
    //客户负责人名称
    private String responsName;

    //部门名称
    private String deptName;

    //账户名称
    private String advertiserName;

    //广告账户
    private String advertiserId;

    //账户主体
    private String advertiserSubject;

    //代理商
    private String agentName;
    //代理商ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 代理商类型描述
    private String agentTypeDesc;

    //账户类型名称
    private String acctTypeName;

    //账户类型
    private Long acctTypeId;

    //账户ID
    private String xhsAcctTypeId;

    //系统标签
    private String systemTagName;

    //系统标签ID
    private Long systemTagId;

    //行业类型
    private String industryTypeName;

    //行业类型id
    private Long industryTypeId;

    //一级分类
    private String firstIndustryName;
    //一级分类ID
    private Long firstIndustryId;

    //二级分类
    private String secondIndustryName;
    //二级分类ID
    private Long secondIndustryId;

    //投放形式
    private String distributionModeName;

    //投放形式id
    private Long distributionModeId;

    //返点类型
    private String rebateTypeName;

    //对公政策
    private BigDecimal publicPolicy;

    //对公后返
    private BigDecimal publicAfter;

    //对私政策
    private BigDecimal privatePolicy;

    //对私后返
    private BigDecimal privateAfter;

    //账户状态 1，启用 2，禁用
    private Integer acctStatus;

    // 客户媒介名称
    private String businessName;
    // 客户商务名称
    private String mediumName;

    //创建人id
    @JsonIgnore
    private String createId;
    //创建人
    private String createBy;

    //创建时间
    private String createTime;
}
