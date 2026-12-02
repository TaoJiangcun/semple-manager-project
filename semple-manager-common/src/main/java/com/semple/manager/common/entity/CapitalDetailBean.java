package com.semple.manager.common.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName CapitalDetailBean
 * @Description 资金类型明细
 * @Author aofaming
 * @Date 2024/6/6 15:54
 * @Version 1.0
 */
@Data
public class CapitalDetailBean {


    /**资金类型**/
    private String capitalType;

    /**金额**/
    private BigDecimal transferBalance;
}
