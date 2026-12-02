package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/7/18 14:10
 * @description: 二代订单入参
 */
@Data
public class TransRecordSecondaryReqVo {

    /**
     * 平台ID
     */
    private String platformId;

    /**
     * 交易类型（1：充值  2：退款）
     */
    @NotNull(message = "交易类型不能为空")
    private Integer tranType;

    /**
     * 代理商ID
     */
    @NotNull(message = "代理商ID不能为空")
    private Long agentId;

    /**
     * 客户ID
     */
    @NotBlank(message = "客户ID不能为空")
    private String custId;

    /**
     * 资金账户ID
     */
    @NotBlank(message = "资金账户ID不能为空")
    private String customerReserveId;

    /**
     * 账户ID
     */
    @NotBlank(message = "账户ID不能为空")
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
    @NotNull(message = "交易时间不能为空")
    private Date tranTime;

    /**
     * 交易金额（正数）
     */
    @NotNull(message = "交易金额不能为空")
    private BigDecimal tranAmount;

    /**
     * 返点类型
     */
    @NotBlank(message = "返点类型不能为空")
    private String rebateTypeName;

    /**
     * 返点政策
     */
    @NotNull(message = "返点政策不能为空")
    private BigDecimal rebatePolicy;

    /**
     * 交易凭证
     */
    private String tranVoucher;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否改变资金（1：改变  0：不改变）
     */
    @NotNull(message = "是否改变资金不能为空")
    private Integer changeReserve;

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
     * 公司ID
     */
    @JsonIgnore
    private Long corporateId;

    /**
     * 创建人
     */
    @JsonIgnore
    private String userId;
}
