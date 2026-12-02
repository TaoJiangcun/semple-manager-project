package com.semple.manager.report.bean.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PerformanceCountVo {

    private String userId;

    private Integer count;

    private Integer acctTypeId;

    private BigDecimal cost;
}
