package com.semple.manager.base.vo.resp.ocean;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/12/2 16:19
 * @description: 巨量二代钱包分页返回
 */
@Data
public class WalletSecondAcctInfoRespVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 钱包id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;

    /**
     * 钱包名称
     */
    private String walletName;

    /**
     * 所属客户
     */
    @JsonIgnore
    private String custId;
    private String custName;

    /**
     * 客户负责人
     */
    @JsonIgnore
    private String responsId;
    private String responsName;

    /**
     * 负责人部门
     */
    private String deptName;

    /**
     * 代理商
     */
    @JsonIgnore
    private Long agentId;
    private String agentName;

    /**
     * 账户类型
     */
    private String acctTypeNames;

    /**
     * 标签
     */
    @JsonIgnore
    private Integer tag;
    private String tagNames;

    /**
     * 返点类型
     */
    @JsonIgnore
    private Long rebateTypeId;
    private String rebateTypeName;

    /**
     * 对公政策
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal publicPolicy;

    /**
     * 对公后返
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal publicAfter;

    /**
     * 对私政策
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal privatePolicy;

    /**
     * 对私后返
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal privateAfter;

}
