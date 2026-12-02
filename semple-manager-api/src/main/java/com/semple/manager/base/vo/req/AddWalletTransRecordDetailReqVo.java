package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName AddTransRecordDetailReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 10:18
 * @Version 1.0
 */
@Data
public class AddWalletTransRecordDetailReqVo implements Serializable {

    //所属客户
    private String custId;

    //广告账户id
    private Long walletId;

    //广告账户名称
    private String walletName;


    //系统标签
    private String acctTypeName;

    //系统标签id
    private Long acctTypeId;

    //备款账户
    private String customerReserveName;

    //备款账户id
    private String customerReserveId;


    //代理商
    private String agentName;

    //代理商id
    private Long agentId;

    //营销平台
    private String platformName;

    //金额
    private BigDecimal amount;

    //返点后金额
    private BigDecimal rebateAmount;

    //返点政策
    private BigDecimal rebatePolicy;

    //返点类型
    private String rebateTypeName;

    //交易编号
    private String transNo;

    //关联充值id
    private String  tranOutId;

    //交易id
    private String tranId;

    //交易类型 3 充值，4 退款
    private Integer tranType;

    //交易时间
    private String tranTime;
}
