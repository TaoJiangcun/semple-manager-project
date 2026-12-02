package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName GetRechargeListRespVo
 * @Description 获取钱包账户充值记录vo
 * @Author aofaming
 * @Date 2024/5/22 19:18
 * @Version 1.0
 */
@Data
public class GetRechargeRespVo implements Serializable {


    /**
     * id
     */
    private String id;
    /**
     * 客户id
     */
    private String custId;

    /**
     * 代理商id
     */
    private String agentId;

    /**
     * 代理商名称
     */
    private String agentName;

    /**
     * 账户分类
     */
    private String acctTypeName;
    private Long acctTypeId;

    /**
     * 交易编号
     */
    private String transNo;

    /**
     * 交易凭证
     */
    private String tranVoucher;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 返点后金额
     */
    private BigDecimal rebateAmount;


    /**
     * 备款账户
     */
    private String customerReserveId;

    /**
     * 备款账户
     */
    private String customerReserveName;


    /**
     * 转入账户ID
     */
    private Long tranInWalletvId;

    /**
     * 转入账户名称
     */
    private String tranInWalletName;

    /**
     * 转出账户ID
     */
    private Long tranOutWalletId;

    /**
     * 转出账户名称
     */
    private String tranOutWalletName;

    /**
     * 返点政策
     */
    private BigDecimal rebatePolicy;

    /**
     * 返点类型名称
     */
    private String rebateTypeName;

    /**
     * 已退金额
     */
    private BigDecimal refundAmount;

    /**
     * 交易时间
     */
    private Date tranTime;
}
