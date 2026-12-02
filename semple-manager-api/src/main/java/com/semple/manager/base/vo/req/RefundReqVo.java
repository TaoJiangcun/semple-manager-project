package com.semple.manager.base.vo.req;


import lombok.Data;

import java.math.BigDecimal;

@Data
public class RefundReqVo {

    private String id;

    private BigDecimal refundAmount;
}
