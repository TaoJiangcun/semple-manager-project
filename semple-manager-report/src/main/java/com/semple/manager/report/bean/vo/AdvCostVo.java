package com.semple.manager.report.bean.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdvCostVo {

    private Long advertiserId;


    private String acctId;

    private BigDecimal cost;
}
