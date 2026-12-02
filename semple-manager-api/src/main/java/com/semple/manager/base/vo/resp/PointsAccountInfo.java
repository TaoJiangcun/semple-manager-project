package com.semple.manager.base.vo.resp;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年06月17日 21:12
 * @description 积分账户风控信息
 */
@Data
public class PointsAccountInfo {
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
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    //账户主体
    private String advertiserSubject;

    private String oceanAdvertiserStatus;

    //代理商
    private String agentName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;
    //账户类型名称
    private String acctTypeName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long firstIndustryId;
    //一级分类
    private String firstIndustryName;
    //二级分类
    @JsonSerialize(using = ToStringSerializer.class)
    private Long secondIndustryId;
    private String secondIndustryName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long systemTagId;
    private String systemTagName;

    private Integer minorViolation;

    private Integer majorViolation;

    @TableField(exist = false)
    private BigDecimal yesterdayConsumeCount;

    @TableField(exist = false)
    private BigDecimal to30DaysConsumeCount;
}
