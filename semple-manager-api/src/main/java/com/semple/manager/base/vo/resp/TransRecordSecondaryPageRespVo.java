package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/7/22 10:23
 * @description: 二代订单分页
 */
@Data
public class TransRecordSecondaryPageRespVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 公司ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long corporateId;

    /**
     * 平台ID
     */
    private String platformId;

    /**
     * 交易类型（1：充值  2：退款）
     */
    private Integer tranType;
    private String tranTypeName;

    /**
     * 代理商ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
    private String agentName;

    /**
     * 客户ID
     */
    private String custId;
    private String custName;

    /**
     * 资金账户ID
     */
    private String customerReserveId;
    private String customerReserveName;

    /**
     * 账户ID
     */
    private String accountId;

    /**
     * 账户名称
     */
    private String accountName;

    /**
     * 交易时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date tranTime;

    /**
     * 交易金额（正数）
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal tranAmount;

    /**
     * 返点类型
     */
    private String rebateTypeName;

    /**
     * 返点政策
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal rebatePolicy;

    /**
     * 返后金额（充值为负，退款为正）
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal rebateAmount;

    /**
     * 交易凭证
     */
    private String tranVoucher;

    /**
     * 是否改变资金（1：改变  0：不改变）
     */
    private Integer changeReserve;

    /**
     * 备注
     */
    private String remark;

    /**
     * 账户分类名称（巨量、快手）
     */
    private String acctTypeName;

    /**
     * 行业分类名称（巨量、腾讯）
     */
    private String industryClassName;

    /**
     * 行业平台名称（腾讯）
     */
    private String industryPlatformName;

    /**
     * 系统标签名称（巨量）
     */
    private String systemTagName;

    /**
     * 添加时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;

    /**
     * 添加人
     */
    private String createBy;
    private String createdName;
}
