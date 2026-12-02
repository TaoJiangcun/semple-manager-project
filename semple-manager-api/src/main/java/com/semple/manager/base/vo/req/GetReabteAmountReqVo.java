package com.semple.manager.base.vo.req;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GetReabteAmountReqVo {


    private BigDecimal rebatePolicy;

    private String rebateTypeName;


    private BigDecimal amount;
}
