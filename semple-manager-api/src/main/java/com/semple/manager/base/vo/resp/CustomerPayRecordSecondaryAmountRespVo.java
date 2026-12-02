package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/** 二代打款及退款金额统计结果。 */
@Data
public class CustomerPayRecordSecondaryAmountRespVo {

    /** 打款金额（business_type=1）。 */
    private BigDecimal payAmount;

    /** 退款金额（business_type=2）。 */
    private BigDecimal refundAmount;
}
