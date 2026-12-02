package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;


@Data
public class SettleAdvInfoRespVo implements Serializable {



    private String id;

    //结算id
    private String settleId;

    //结算时间
    private String settleTime;

    //广告账户id
    private String advertiserId;

    //广告账户名称
    private String advertiserName;

    //结算标准 1 赠款，2非赠款，3赠款+非赠款
    private String settleStandardName;

    private String settleStandard;

    //服务费点数
    private BigDecimal serviceFeesRate;

    //服务费金额
    private BigDecimal serviceFeesAmount;

    //消耗金额
    private BigDecimal costAmount;

    private Long agentId;

    //代理商id
    private String agentName;


    private Long acctTypeId;

    //账户类型id
    private String acctTypeName;
}
