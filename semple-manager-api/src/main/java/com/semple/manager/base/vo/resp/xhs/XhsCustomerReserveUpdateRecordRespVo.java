package com.semple.manager.base.vo.resp.xhs;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class XhsCustomerReserveUpdateRecordRespVo implements Serializable {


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
    private String optType;

    //操作原因
    private String reason;

    //广告账户id
    private String advertiserId;

    //广告账户名称
    private String advertiserName;

    //返点类型名称
    private String rebateTypeName;

    //返点政策
    private BigDecimal rebatePolicy;

    //实际金额
    private BigDecimal rebateAmount;


    private String approvalStatus;

    private String refuseReason;

    //创建人
    private String createBy;

    //创建时间
    private String createTime;

    //凭证截图
    private List<String> fileList;
}
