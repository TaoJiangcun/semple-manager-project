package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年06月23日 16:38
 * @description
 */
@Data
public class QueryHistoryRebateInfoRespVo {
    //广告账户
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;
    //账户名称
    private String advertiserName;
    private String advertiserSubject;
    // 客户名称
    private String custName;

    //客户负责人
    private String responsName;
    // 客户负责人部门i
    private String deptName;

    //一级分类
    @JsonSerialize(using = ToStringSerializer.class)
    private Long firstIndustryId;

    //二级分类
    @JsonSerialize(using = ToStringSerializer.class)
    private Long secondIndustryId;

    private String firstIndustryName;
    private String secondIndustryName;

    private String agentName;

    private String acctTypeName;

    private String industryClassName;

    private String systemTagName;

    // 投放形式id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long distributionModeId;
    private String distributionModeName;

    // 返点类型名
    private String rebateTypeName;

    // 对公政策
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal publicPolicy;

    // 对公后返
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal publicAfter;

    // 对私政策
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal privatePolicy;

    // 对私后返
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal privateAfter;


// ----------------------------------- 小红书 -----------------------------------
    // 子账户名称
    private String subAdvertiserName;

    // 子账户id
    private String subAdvertiserId;

    // 投放账号id
    private String campaignAccountId;



    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private Date effectiveTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private Date endTime;
}
