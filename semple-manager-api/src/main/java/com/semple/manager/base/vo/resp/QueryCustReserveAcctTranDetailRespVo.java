package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName QueryCustReserveAcctTranDetailRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/29 15:04
 * @Version 1.0
 */
@Data
public class QueryCustReserveAcctTranDetailRespVo implements Serializable {


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String tranType;


    private String tranAmount;


    private String totalAmount;

    private BigDecimal reserveBalance;

    private BigDecimal advancesUsedAmount;

    private BigDecimal advancesModifiedAmount;

    private BigDecimal reserveModifiedAmount;

    private String tranNo;

    private String createTime;


    /**
     * 描述
     */
    private String description;
}
