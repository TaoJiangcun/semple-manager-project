package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年06月04日 14:59
 * @description
 */
@Data
public class QueryOceanAdvertiserInfoRespVo {
    private Long id;
    //状态
    private String advertiserStatus;
    // 广告主id
    private Long advertiserId;
    //一级行业名称
    private String firstIndustryName;
    //二级行业名称
    private String secondIndustryName;
    //广告账户名
    private String advertiserName;
    // 广告主公司名称
    private String advCompanyName;
    // 广告主公司ID
    private Long advCompanyId;
    //广告主账户创建时间
    private String adCreateTime;
    // 广告主账户与代理商账户的绑定时间
    private String bindTime;
    // 账户报备类型
    private String selfOperationTag;
    // 一代代理商公司名称
    private String firstAgentCompanyName;
    // 一代代理商公司ID
    private Long firstAgentCompanyId;
    // 一级代理商账户名称
    private String firstAgentName;
    // 一级代理商账户ID
    private Long firstAgentId;
    // 直客销售名称
    private String customerSaleName;
    // 对公认证过期时间
    private String authExpireDate;
    // 联系人姓名
    private String contactName;
    // 竞价权限负责人id
    private Long optimizerId;
    // 竞价权限负责人姓名
    private String optimizerName;
    // 竞价权限协作者
    private String collaborators;
    // 品牌权限负责人id
    private Long brandOptimizerId;
    // 品牌权限负责人姓名
    private String brandOptimizerName;
    // 品牌权限协作者
    private String brandCollaborators;
    // 销售ID
    private Long saleId;
    // 销售名称
    private String saleName;
    /**
     * 所属客户
     */
    private String custId;
    private String custName;
    private String responsName;
    private String responsDept;
    private String rebateTypeName;

    private BigDecimal publicPolicy;
    private BigDecimal publicAfter;
    private BigDecimal privatePolicy;
    private BigDecimal privateAfter;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;
    /**
     * 钱包账户名称
     */
    private String walletName;
}
