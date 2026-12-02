package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2026/5/13 10:10
 * @description:
 */
@Data
public class CompanyPaidAmountRespVo {

    /**
     * 客户实付
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal paymentAmount;

    /**
     * 代理商利润
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal agentProfit;
}
