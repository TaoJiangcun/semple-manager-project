package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName QueryAdvAcctRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/2 15:54
 * @Version 1.0
 */
@Data
public class QueryTxAdvAcctRespVo implements Serializable {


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


    //代理商
    private String agentName;
    //代理商ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    //行业类型
    private String industryClassName;

    //行业类型id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long industryClassId;

    //一级分类
    private String firstIndustry;

    //二级分类
    private String secondIndustry;

    //投放形式
    private String distributionMode;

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

    //创建人id
    private String createBy;
    //创建人
    private String createUser;

    //创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
