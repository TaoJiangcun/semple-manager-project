package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2026年03月02日 14:35
 * @description
 */
@Data
public class QueryCustInvoiceStatsDetailRespVo {
    private String id;
    private String custName;
    private String invoiceSubject;
    private Integer invoiceType;
    private String invoiceTypeDesc;
    private Integer blueInvoiceMethod;
    private String blueInvoiceMethodDesc;
    private Integer invoiceDetail;
    private String invoiceDetailDesc;
    private String invoiceTitle;

    private Integer invoiceTitleType;
    private String invoiceTitleTypeDesc;
    private String tin;

    private String bankNum;

    private String openingBank;
    private String approvalSatusCode;
    private String approvalSatusDesc;

    // 开票金额
    private BigDecimal invoiceAmount;
}
