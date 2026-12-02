package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年12月18日 17:33
 * @description
 */
@Data
public class RedInvoiceBlueInvoiceRelationResp {
    private Long redInvoiceId;

    private String redInvoiceNum;

    private Long blueInvoiceId;

    // 红票关联蓝票金额
    private BigDecimal remainingRedInvoiceAmount;

    //红票开票金额
    private BigDecimal redInvoiceAmount;
    //蓝票开票金额
    private BigDecimal blueInvoiceAmount;
}
