package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/6/18 11:54
 * @description: 巨量消耗报表统计回显
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OceanConsumeReportStatisticsRespVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 广告账户id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    /**
     * 广告账户名称
     */
    private String advertiserName;

    /**
     * 日期
     */
    private String dateStr;

    /**
     * 公司ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long companyId;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 客户ID
     */
    private String custId;

    /**
     * 客户名称
     */
    private String custName;

    /**
     * 客户负责人id
     */
    private String responsId;

    /**
     * 客户负责人名称
     */
    private String responsName;

    /**
     * 客户负责人部门
     */
    private String responsDept;

    /**
     * 商务名称
     */
    private String businessName;

    /**
     * 客户联系人
     */
    private String liaison;

    /**
     * 一级行业
     */
    private String firstIndustry;

    /**
     * 二级行业
     */
    private String secondIndustry;

    /**
     * 代理商Id
     */
    private Long agentId;

    /**
     * 代理商名称
     */
    private String agentName;

    /**
     * 行业分类ID
     */
    private Long acctId;

    /**
     * 行业分类名称
     */
    private String acctName;

    /**
     * 总消耗
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal cost;

    /**
     * 赠款消耗
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal grantCost;

    /**
     * 非赠款消耗
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal noGrantCost;

    /**
     * 返点类型
     */
    private String rebateTypeName;

    /**
     * 系统标签名称
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long systemTagId;

    /**
     * 系统标签
     */
    private String systemTagName;

    /**
     * 对公前返
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal publicBefore;

    /**
     * 对公后返
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal publicAfter;

    /**
     * 对私前返
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal privateBefore;

    /**
     * 对私后返
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal privateAfter;

    /**
     * 后返金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal refundAmount;
}
