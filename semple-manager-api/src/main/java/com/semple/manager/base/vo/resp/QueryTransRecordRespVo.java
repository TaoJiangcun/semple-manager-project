package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName QueryTransRecordRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/2 12:39
 * @Version 1.0
 */
@Data
public class QueryTransRecordRespVo implements Serializable {


    private String id;
    private String tranType;
    private String tranOutAdvId;
    private String tranOutAdvName;
    private String tranInAdvId;
    private String tranInAdvName;
    private BigDecimal amount;

    private BigDecimal rebateAmount;

    // 剩余金额
    private BigDecimal remainAmount;

    //实付金额
    private BigDecimal truthAmount;

    private String custId;
    private String custName;
    private String responsName;
    private String deptName;
    private String acctTypeClassName;
    private String acctId;
    private String tranVoucher;
    private String transNo;
    private Integer tranStatus;
    private String tranTime;
    private String reason;
    /**
     * 扣除资金备注
     */
    private String deductFundRemark;

    /**
     * 订单类型
     */
    private String orderTypeStr;

    /**
     * 代理商id
     */
    @JsonIgnore
    private Long agentId;

    /**
     * 代理商类型 （1:一级代理  2:二级代理）
     */
    private Integer agentType;
}
