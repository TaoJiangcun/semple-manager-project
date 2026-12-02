package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年02月21日 10:22
 * @description 开票记录按月开票打款统计
 */
@Data
public class InvoicePayRecordMonCountRespVo {
    // 月份
    private String month;
    // 打款金额
    private BigDecimal totalPaymentAmount;
    // 可开票金额
    private BigDecimal invoiceableAmount;
}
