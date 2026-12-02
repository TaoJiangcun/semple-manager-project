package com.semple.manager.common.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName: QueryTransferBalance
 * @Description:
 * @Author: qinjing
 * @Date:2024/5/8 16:45
 * @Version: 1.0
 */
@Data
public class QueryXhsTransferBalanceResp {

    /**
     * 子账户id
     */
    private String vsellerId;

    /**
     * 现金金额
     */
    private BigDecimal cashAmount;

    /**
     * 授信金额
     */
    private BigDecimal creditGrantingAmount;

    /**
     * 赔付返货余额
     */
    private BigDecimal compensationReturnAmount;

}
