package com.semple.manager.base.vo.req;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/4/17 16:03
 * @description: 开票记录分页参数
 */
@Data
public class InvoiceApprovalPageReqVo {

    private String approvalStatusCode;

    private String approvalCode;

    private String custId;

    private String invoiceSubject;

    private Integer invoiceType;

    private String invoiceTitle;

    private BigDecimal amount;
//
//    private Integer payInvoiceCount;

    private Integer applyType;

    // 先开后付时使用，1、未关联，2、已关联
    private Integer isRelation;

    private String id;

    private Long corporateId;

    private String startDay;

    private String endDay;

    private Integer pageIndex;

    private Integer pageSize;
}
