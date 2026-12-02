package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2026年03月02日 14:35
 * @description
 */
@Data
public class QueryCustPaymentInvoiceStatsRespVo {
    private String custId;
    private String custName;
    private String businessId;
    private String businessName;
    private String mediumId;
    private String mediumName;
    private String responsId;
    private String responsName;
    // 客户部门id
    private String deptName;

    // 总打款金额
    private BigDecimal totalPaymentAmount;

    // 总退款金额
    private BigDecimal totalRefundAmount;

    // 实际打款 总打款金额-总退款金额
    private BigDecimal availablePaymentAmount;

    // 总开票金额
    private BigDecimal totalInvoiceAmount;

    // 总红票金额
    private BigDecimal totalRedInvoiceAmount;

    // 实际开票 总开票金额-总红票金额
    private BigDecimal availableInvoiceAmount;

    // 待开票金额 = 实际打款-实际开票
    private BigDecimal remainingInvoiceAmount;


}
