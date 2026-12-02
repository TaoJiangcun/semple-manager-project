package com.semple.manager.base.bean.ocean;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;


/****
 * @Description: 服务费结算广告账户
 * @Author: aofaming
 * @Date: 2025-08-06 14:05:07
 */
@Data
public class SettleAdvInfo extends BaseEntity {


    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    private String recordId;
    //结算id
    private String settleId;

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
