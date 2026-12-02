package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName AddTransRecordDetailReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/27 10:18
 * @Version 1.0
 */
@Data
public class AddTransRecordDetailReqVo implements Serializable {


    //添加这一行，固定版本号
    private static final long serialVersionUID = 1L;


    //所属客户
    private String custId;

    //广告账户id
    private Long advertiserId;

    //广告账户名称
    private String advertiserName;

    //系统标签
    private String systemTagName;

    //系统标签Id
    private Long systemTagId;

    //系统标签
    private String acctTypeName;

    //系统标签id
    private Long acctTypeId;

    //备款账户
    private String customerReserveName;

    //备款账户id
    private String customerReserveId;

    //行业分类
    private String industryClassName;


    private String agentRebateTypeName;

    /**
     * 代理商实付金额
     */
    private BigDecimal agentRebateAmount;
    /**
     * 代理商返点
     */
    private BigDecimal agentRebatePolicy;

    //行业分类id
    private Long industryClassId;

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

    //后返政策
    private BigDecimal afterPolicy;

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
