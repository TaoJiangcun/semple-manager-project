package com.semple.manager.base.vo.resp;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2024/12/30 14:12
 * @description: 可退款金额
 */
@Data
public class QueryRefundableAmountRespVO {

    /**
     * 主体已打款金额
     */
    private String mainPaymentAmount;

    /**
     * 主体可开票金额
     */
    private String mainInvoicableAmount;

    /**
     * 主体已退款金额
     */
    private String mainRefundedAmount;

    /**
     * 主体可退款金额
     */
    private String mainRefundableAmount;

    /**
     * 账户余额
     */
    private String accountAmount;

    /**
     * 实际可退金额
     */
    private String actualRefundableAmount;

    /**
     * 主体已开红票金额
     */
    private String mainRedInvioceAmount;
}
