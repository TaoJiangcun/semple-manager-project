package com.semple.manager.report.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年09月11日 9:38
 * @description
 */
@Data
public class XhsDailyConsumptionRespVo {
    private String year;
    private String dateStr;
    private BigDecimal fee;
}
