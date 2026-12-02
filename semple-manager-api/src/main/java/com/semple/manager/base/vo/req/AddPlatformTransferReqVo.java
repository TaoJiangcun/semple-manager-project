package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName AddPlatformTransferReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 15:32
 * @Version 1.0
 */
@Data
public class AddPlatformTransferReqVo implements Serializable {



    /**
     * 主键id
     */
    private String id;
    /**
     * 交易id
     */
    private String tranId;


    /**
     * 广告账户id
     */
    private String advertiserId;


    /**
     * 广告账户名称
     */
    private String advertiserName;

    /**
     * 营销平台
     */
    private String platform;


    private String platformId;
    /**
     * 代理商
     */
    private String agent;


    private String agentId;


    /**
     * 账户分类
     */
    private String accountClass;

    /**
     * 账户分类id
     */
    private String accountClassId;


    /**
     * 行业分类
     */
    private String industryClass;

    /**
     * 行业分类
     */
    private String industryClassId;
    /**
     * 系统标签
     */
    private String systemTag;

    /**
     * 所属客户
     */
    private String custId;

    /**
     * 备款账户
     */
    private String reserveFund;



    /**
     * 返点前金额
     */
    private BigDecimal preReturnAmount;

    /**
     * 返点后金额
     */
    private BigDecimal postReturnAmount;

    /**
     * 返点
     */
    private BigDecimal returnPoint;


    /**
     * 返点类型
     */
    private String returnPointType;

    /**
     * 交易时间
     */
    private Date tranTime;

    /**
     * 交易类型 1.转出，2.转入，3.充值，4.退款
     */
    private String tranType;

    /**
     * 交易状态
     */
    private String tranStatus;

    /**
     * 交易凭证
     */
    private String tranVoucher;

    /**
     * 媒介名称
     */
    private String mediumName;

    /**
     * 原因
     */
    private String reason;


    /**
     * 媒介ID
     */
    private String mediumId;

    /**
     * 媒介手机号
     */
    private String phone;
}
