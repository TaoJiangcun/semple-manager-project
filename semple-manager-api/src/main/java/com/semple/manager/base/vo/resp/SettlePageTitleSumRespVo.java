package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2026年03月26日 16:42
 * @classname SettlePageTitleCountRespVo
 * @description 结算列表统计
 */
@Data
public class SettlePageTitleSumRespVo {

    private BigDecimal settledAmount;

    private BigDecimal pendingSettlementAmount;
}
