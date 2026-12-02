package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName AddTransRecordReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/26 19:10
 * @Version 1.0
 */
@Data
public class AddWalletTransRecordReqVo implements Serializable {


    private String id;

    //所属客户
    private String custId;

    //代理商id
    private Long agentId;

    //账户类型
    private String acctTypeName;

    //账户类型Id
    private Long acctTypeId;


    private String acctId;

    //交易编号
    private String transNo;

    //交易凭证
    private String tranVoucher;


    //交易金额
    private BigDecimal amount;

    //返点后金额
    private BigDecimal rebateAmount;

    //返点政策
    private BigDecimal rebatePolicy;

    //返点类型
    private String rebateTypeName;

    //备款账户id
    private String customerReserveId;

    //转入钱包账户id
    private Long tranInWalletId;

    //转入账户名称
    private String tranInWalletName;

    //转出账户id
    private Long tranOutWalletId;

    //转出账户名称
    private String tranOutWalletName;

    //交易类型 3 充值，4 退款
    private Integer tranType;

    //交易时间
    private Date tranTime;

    //交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败
    private Integer tranStatus;


    /**
     * 订单类型 1:自动交易 2:手动补录
     */
    private Integer orderType;
}
