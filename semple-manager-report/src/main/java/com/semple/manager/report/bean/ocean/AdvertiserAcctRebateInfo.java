package com.semple.manager.report.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.report.bean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName AdvertiserInfo
 * @Description 广告账户返点信息表
 * @Author aofaming
 * @Date 2024/6/27 17:42
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("advertiser_acct_rebate_info")
public class AdvertiserAcctRebateInfo extends BaseEntity implements Serializable {


    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /// 广告账户记录id
    private Long advAcctId;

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

    //账户类型
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    private Long acctTypeRuleId;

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

    private Long industryClassInfoId;
    private Long rebateId;
    private Long rebateTypeId;
    // 对公政策
    private BigDecimal publicPolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私政策
    private BigDecimal privatePolicy;

    // 对私后返
    private BigDecimal privateAfter;

    // 返点结束时间
    private Date endTime;

}
