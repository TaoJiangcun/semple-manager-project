package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName QueryTransDetailRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/2 14:51
 * @Version 1.0
 */
@Data
public class QueryTransDetailRespVo implements Serializable {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String tranTime;

    private String tranType;

    private String advertiserId;

    private String advertiserName;

    private BigDecimal amount;

    private BigDecimal rebatePolicy;
    /**
     * 后返政策
     */
    private BigDecimal rebateAfterPolicy;

    private String rebateTypeName;

    private BigDecimal rebateAmount;

    /**
     * 代理商返点
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal agentRebatePolicy;

    /**
     * 代理商后返
     */
    private BigDecimal agentRebateAfterPolicy;

    /**
     * 代理商实付金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal agentRebateAmount;

    /**
     * 代理商利润
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal agentProfit;

    private String agentRebateTypeName;

    private String custId;

    private String custName;

    private String responsName;

    private String deptName;

    private String businessName;

    private String customerReserveId;

    private String customerReserveName;

    private String customerReserveType;

    private String agentName;

    private String acctTypeClassName;

    private String systemTagName;

    private String industryClassName;

    private String transNo;

    private String tranOutId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranId;

    /**
     * 关联充值单
     */
    private String tranOutNo;

    /**
     * 对私利润系数
     */
    private BigDecimal profitCoefficient;

    /**
     * 是否对公（1：对公 2：对私）
     */
    private Boolean isPublic;
}
