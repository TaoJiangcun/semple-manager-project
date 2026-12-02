package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/2/19 15:36
 * @description: 查询打款单可退金额
 */
@Data
public class QueryPayRefundAmountRespVo {

    /**
     * 打款记录id
     */
    private String id;

    /**
     * 打款金额
     */
    private BigDecimal payAmount;

    /**
     * 已退金额
     */
    private BigDecimal refundAmount;

    /**
     * 剩余可退金额
     */
    private BigDecimal enableAmount;
}
