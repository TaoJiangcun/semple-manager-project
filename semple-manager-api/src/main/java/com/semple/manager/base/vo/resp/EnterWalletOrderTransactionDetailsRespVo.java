package com.semple.manager.base.vo.resp;

import com.semple.manager.base.vo.req.TransactionDetailsPointReqVo;
import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/5 11:30
 * @description: 钱包交易明细
 */
@Data
public class EnterWalletOrderTransactionDetailsRespVo {

    /**
     * uuid
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 类型 充值或退款
     */
    private String type;

    /**
     * 钱包id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;

    /**
     * 钱包名称
     */
    private String walletName;

    /**
     * 交易金额
     */
    private String transactionAmount;

    /**
     * 返点相关信息 (返点、返点类型名称、实付金额、资金账户、资金账户ID)
     * 正常只有一条，充值场景 如果用户配了对公对私账户，需要用户选择用哪个，这里就做list让用户选。
     * 退款、转账场景都只有1个元素，充值场景可能2个
     */
    private List<TransactionDetailsPointReqVo> pointInfoList;

    /**
     * 代理商名称
     */
    private String agentName;

    /**
     * 账户分类
     */
    private String acctTypeName;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;


    /**
     * 关联充值单
     */
    private String relationTransNo;

}
