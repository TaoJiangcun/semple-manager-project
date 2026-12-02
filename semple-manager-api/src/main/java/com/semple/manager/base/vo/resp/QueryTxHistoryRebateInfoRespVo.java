package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年06月23日 16:38
 * @description
 */
@Data
public class QueryTxHistoryRebateInfoRespVo {
    //广告账户
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;
    //账户名称
    private String advertiserName;
    // 客户名称
    private String custName;

    //客户负责人
    private String responsName;
    // 客户负责人部门i
    private String deptName;

    private String firstIndustry;
    private String secondIndustry;

    private String agentName;

    private String industryClassName;

    private String distributionMode;

    // 返点类型名
    private String rebateTypeName;
    // 对公政策
    private BigDecimal publicPolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私政策
    private BigDecimal privatePolicy;

    // 对私后返
    private BigDecimal privateAfter;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private Date effectiveTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private Date endTime;
}
