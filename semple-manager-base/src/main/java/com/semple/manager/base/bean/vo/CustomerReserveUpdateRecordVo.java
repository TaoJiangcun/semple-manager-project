package com.semple.manager.base.bean.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CustomerReserveUpdateRecordVo implements Serializable {


    private String id;

    //所属客户
    private String custId;

    //所属客户名称
    private String custName;

    //所属资金账户id
    private String reserveFundId;

    //资金账户名称
    private String reserveFundName;

    //金额
    private BigDecimal amount;

    //资金操作类型 1加款 2减款
    private Integer optType;

    //操作原因
    private String reason;

    //广告账户id
    private String advertiserId;

    private Integer approvalStatus;

    //广告账户名称
    private String advertiserName;

    //返点类型名称
    private String rebateTypeName;

    //返点政策
    private BigDecimal rebatePolicy;

    //实际金额
    private BigDecimal rebateAmount;


    private String createBy;

    private String openUserId;
}
