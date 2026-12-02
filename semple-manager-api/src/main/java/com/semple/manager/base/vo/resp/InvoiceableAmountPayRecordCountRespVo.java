package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年02月24日 11:04
 * @description 可开金额，打款记录统计
 */
@Data
public class InvoiceableAmountPayRecordCountRespVo {
    // 打款记录id
    private String payRecordId;

    // 可开金额
    private BigDecimal invoiceableAmount;

    private String receivedTime;
}
