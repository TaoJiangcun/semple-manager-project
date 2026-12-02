package com.semple.manager.base.vo.req;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/4/17 16:03
 * @description: 开票记录分页参数
 */
@Data
public class RedInvoiceApprovalPageReqVo {

    private String approvalStatusCode;

    private String custId;

    private String invoiceSubject;


    private Long invoiceTitleId;

    private BigDecimal amount;

    private String blueInvoiceNumber;

    private String redInvoiceNum;

    private Long id;

    private Long corporateId;

    private Integer pageIndex;

    private Integer pageSize;
}
