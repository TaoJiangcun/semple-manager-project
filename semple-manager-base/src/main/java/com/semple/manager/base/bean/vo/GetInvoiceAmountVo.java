package com.semple.manager.base.bean.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GetInvoiceAmountVo {

    //公司名称
    private String companyName;

    //打款金额
    private BigDecimal totalPayAmount;

    //退款及金额
    private BigDecimal totalRefundAmount;

    //开票金额
    private BigDecimal totalInvoiceAmount;

    //红票金额
    private BigDecimal totalRedAmount;
}
