package com.semple.manager.base.vo.req;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年02月19日 16:10
 * @description 新增打款发票关系
 */
@Data
public class AddCustomerPayInvoiceRelationReq {
    /**
     * 打款记录ID
     */
    private String payRecordId;

    /**
     * 拆分明细金额
     */
    private BigDecimal amount;

}
