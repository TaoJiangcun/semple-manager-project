package com.semple.manager.report.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.report.bean.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AdvertiserInfo
 * @Description 广告账户表
 * @Author aofaming
 * @Date 2024/6/27 17:42
 * @Version 1.0
 */
@Data
public class AdvertiserAcctInfo extends BaseEntity implements Serializable {


    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //所属客户id
    private String custId;

    //账户名称
    private String advertiserName;

    //账户主体
    private String advertiserSubject;

    //广告账户
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    //平台
    private String plaftormId;

    //代理商
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 巨量广告账户状态
    private String oceanAdvertiserStatus;

    //账户类型
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    //系统标签
    @JsonSerialize(using = ToStringSerializer.class)
    private Long systemTagId;

    // 投放形式id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long distributionModeId;

    //一级分类
    @JsonSerialize(using = ToStringSerializer.class)
    private Long firstIndustryId;

    //二级分类
    @JsonSerialize(using = ToStringSerializer.class)
    private Long secondIndustryId;


    //账户状态 1，启用 2，禁用
    private Integer acctStatus;
}
