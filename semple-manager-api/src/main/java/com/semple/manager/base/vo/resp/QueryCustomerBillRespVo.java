package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class QueryCustomerBillRespVo implements Serializable {


    private String id;

    //交易时间
    private String tranTime;
    //交易内容
    private String tranContent;

    //转出账户id
    private String tranOutId;

    //转出账户名称
    private String tranOutName;

    //转入账户id
    private String tranInId;

    //转入账户名称
    private String tranInName;

    //交易金额
    private BigDecimal tranAmount;

    //实付金额
    private BigDecimal truthAmount;

    //剩余金额
    private BigDecimal remainAmount;

    //交易编号
    private String tranNo;

    //交易id
    private String tranId;

    //所属客户
    private String custId;

    //所属客户名称
    private String custName;

    //负责人id
    private String responsId;

    //负责人
    private String responsName;

    //资金账户
    private String reserveFundId;

    //资金账户名称
    private String reserveFundName;

    //交易类型code
    private String tranCode;

    //平台id
    private String platformId;

}
