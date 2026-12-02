package com.semple.manager.base.vo.resp.ocean;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2026年03月26日 13:48
 * @description 查询客户备款账户金额
 */
@Data
public class QueryCustReserveAcctAmountRespVo {
    private String custId;
    private BigDecimal amount;
}
