package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class QueryAdvancesInfoTitleSumRespVo {
    // 总垫款
    private BigDecimal totalAdvancesAmount;

    // 已使用
    private BigDecimal usedAmount;

    // 待使用
    private BigDecimal unUsedAmount;
}

