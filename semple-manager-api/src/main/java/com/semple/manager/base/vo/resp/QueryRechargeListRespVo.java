package com.semple.manager.base.vo.resp;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class QueryRechargeListRespVo {

    //交易id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //广告账户id
    private String advertiserId;

    //广告账户名称
    private String advertiserName;

    //客户id
    private String custId;

    //客户名称
    private String custName;

    //账户类型id
    private Long acctTypeId;


    //交易时间
    private String tranTime;

    //返点类型
    private String rebateTypeName;

    //交易金额
    private BigDecimal amount;

    //返点政策
    private BigDecimal rebatePolicy;

    //返点金额
    private BigDecimal rebateAmount;

    //资金账户 id
    private String customerReserveId;

    //资金账户名称
    private String customerReserveName;

    //交易编号
    private String transNo;

    //可退金额
    private BigDecimal canRefundAmount;

    //退单金额
    private BigDecimal refundAmount;
}
