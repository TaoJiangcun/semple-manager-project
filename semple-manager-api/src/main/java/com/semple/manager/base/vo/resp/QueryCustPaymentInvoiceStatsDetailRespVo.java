package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2026年03月02日 14:35
 * @description
 */
@Data
public class QueryCustPaymentInvoiceStatsDetailRespVo {
    private String id;
    private String custName;
    //时间
    private String dateTime;
    //客户主体名称
    private String custEntityName;

    //客户主体账号
    private String custEntityNo;

    //公司主体名称
    private String compnayEntituyName;

    //公司主体账号
    private String companyEntityNo;

    // 打款金额
    private BigDecimal paymentAmount;

    // 退款金额
    private BigDecimal refundAmount;

    // 实际打款 总打款金额-总退款金额
    private BigDecimal availablePaymentAmount;

    // 开票金额
    private BigDecimal invoiceAmount;

    // 红票金额
    private BigDecimal redInvoiceAmount;

    // 实际开票 开票金额-红票金额
    private BigDecimal availableInvoiceAmount;

    // 待开票金额 = 打款金额-退款金额-实际开票
    private BigDecimal remainingInvoiceAmount;


}
