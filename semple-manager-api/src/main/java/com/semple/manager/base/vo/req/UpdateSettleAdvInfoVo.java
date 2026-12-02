package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;


/***
 * 添加结算广告账户信息请求vo
 */
@Data
public class UpdateSettleAdvInfoVo implements Serializable {



    private String id;
    
    //广告账户id
    private String advertiserId;

    //广告账户名称
    private String advertiserName;

    //结算标准 1 赠款，2非赠款，3赠款+非赠款
    private String settleStandard;

    //服务费点数
    private BigDecimal serviceFeesRate;

    //服务费金额
    private BigDecimal serviceFeesAmount;

    //消耗金额
    private BigDecimal costAmount;


    //代理商id
    private Long agentId;

    //账户类型id
    private Long acctTypeId;

}
