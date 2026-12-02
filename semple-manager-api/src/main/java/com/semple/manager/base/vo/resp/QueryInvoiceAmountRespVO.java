package com.semple.manager.base.vo.resp;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2024/12/27 15:07
 * @description: 开票金额查询返回实体
 */
@Data
public class QueryInvoiceAmountRespVO {
    /**
     * 主体可开票金额
     */
    private String mainInvoicableAmount;

    /**
     * 主体已打款金额
     */
    private String mainPaymentAmount;

    /**
     * 主体已开票金额
     */
    private String mainInvoicedAmount;

    /**
     * 主体已退款金额
     */
    private String mainRefundedAmount;

    /**
     * 主体已开红票金额
     */
    private String mainRedInvioceAmount;
}
