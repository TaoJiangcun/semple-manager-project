package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/3/31 10:50
 * @description: 对私打款统计
 */
@Data
@NoArgsConstructor
public class PrivatePayRecordStatisticsRespVo {

    /**
     * 打款金额
     */
    @JsonIgnore
    private BigDecimal payAmount;
    private String payAmountStr;

    /**
     * 补录金额
     */
    @JsonIgnore
    private BigDecimal extraAmount;
    private String extraAmountStr;

    public PrivatePayRecordStatisticsRespVo(String payAmountStr, String extraAmountStr) {
        this.payAmountStr = payAmountStr;
        this.extraAmountStr = extraAmountStr;
    }
}
