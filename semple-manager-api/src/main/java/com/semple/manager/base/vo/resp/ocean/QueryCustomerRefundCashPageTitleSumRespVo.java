package com.semple.manager.base.vo.resp.ocean;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2026年03月26日 15:54
 * @classname QueryCustomerRefundCashPageTitleRespVo
 * @description 退款管理列表页数据统计
 */
@Data
public class QueryCustomerRefundCashPageTitleSumRespVo {

    // 已退款
    private BigDecimal refundedAmount;

    // 待退款
    private BigDecimal pendingRefundedAmount;
}
