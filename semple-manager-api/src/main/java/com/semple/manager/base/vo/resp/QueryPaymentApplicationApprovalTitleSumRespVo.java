package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2026年03月26日 17:00
 * @classname QueryPaymentApplicationApprovalTitleSumRespVo
 * @description 付款申请列表数据统计
 */
@Data
public class QueryPaymentApplicationApprovalTitleSumRespVo {

    /**
     * 待付款金额
     */
    private BigDecimal pendingPaymentAmount;

    /**
     * 已付款金额
     */
    private BigDecimal paidAmount;
}
