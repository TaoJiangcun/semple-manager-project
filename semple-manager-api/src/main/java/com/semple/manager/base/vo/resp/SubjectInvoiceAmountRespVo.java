package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SubjectInvoiceAmountRespVo {


    //主体名称
    private String subjectName;

    //打款金额
    private BigDecimal payAmount;

    //已开票金额
    private BigDecimal invoicedAmount;

    //待开票金额
    private BigDecimal  toBeInvoicedAmount;
}
