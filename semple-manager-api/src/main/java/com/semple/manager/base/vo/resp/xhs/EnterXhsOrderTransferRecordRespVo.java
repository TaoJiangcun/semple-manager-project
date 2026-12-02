package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import com.semple.manager.utils.enums.TransferStatusEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/21 09:48
 * @description: 小红书订单补录分页
 */
@Data
public class EnterXhsOrderTransferRecordRespVo {

    /**
     * 退款记录id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 交易时间
     */
    private String transactionTime;

    /**
     * 交易类型
     * 1：充值 2：退款
     */
    private Integer type;

    /**
     * 转入账户id
     */
    private String tranInAdvId;

    /**
     * 转入账户名称
     */
    private String tranInAdvName;
    /**
     * 转出账户id
     */
    private String tranOutAdvId;

    /**
     * 转出账户名称
     */
    private String tranOutAdvName;

    /**
     * 交易金额（单位：元）
     */
    private String amount;

    /**
     * 实付金额（单位：元 带正负号）
     */
    private String paymentAmount;

    /**
     * 剩余金额
     */
    private String remainAmount;

    /**
     * 所属客户
     */
    private String custName;
    private String custId;

    /**
     * 负责人
     */
    private String responName;
    /**
     * 负责人部门
     */
    private String responseDept;

    /**
     * 商务
     */
    private String businessName;

    /**
     * 交易凭证
     */
    private String payVoucher;

    /**
     * 订单类型 1:自动交易 2:手动补录
     */
    private Integer orderType;

    /**
     * 交易状态 {@link TransferStatusEnum}
     */
    private Integer tranStatus;

    /**
     * 失败原因
     */
    private String reason;

    /**
     * 交易编号
     */
    private String transNo;

    /**
     * 是否改变资金（1：改变  0：不改变）
     */
    private Integer changeReserve;

    /**
     * 扣除资金备注
     */
    private String deductFundRemark;

    /**
     * 广告账户ID（不区分转入转出场景）
     */
    private String advertiserId;

    /**
     * 广告账户名称（不区分转入转出场景）
     */
    private String advertiserName;

    /**
     * 代理商实付金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal agentRebateAmount;

    /**
     * 代理商利润
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal agentProfit;

    /**
     * 交易明细
     */
    private List<EnterXhsOrderTransactionDetailsRespVo> children;
}
