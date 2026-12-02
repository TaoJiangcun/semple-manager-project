package com.semple.manager.base.vo.req;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateTranDetailFrozenAmountReqVo implements java.io.Serializable{


    private Long id;


    private BigDecimal frozenAmount;
}
