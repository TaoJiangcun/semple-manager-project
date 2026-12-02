package com.semple.manager.base.vo.req;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class CustBillReqVo implements java.io.Serializable {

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

    //交易编号
    private String tranNo;

    //交易id
    private String tranId;

    //所属客户
    private String custId;

    //资金账户
    private String reserveFundId;

    //交易时间
    private Date tranTime;

    private String tranCode;

    private String platformId;
}
