package com.semple.manager.report.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年09月16日 10:23
 * @description
 */
@Data
public class XhsAveragePointRespVo {
    private String year;
    private String dateStr;
    private BigDecimal averagePoint;
}
