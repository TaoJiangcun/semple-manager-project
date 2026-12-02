package com.semple.manager.report.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年09月12日 10:21
 * @description
 */
@Data
public class XhsDailyConsumptionSubjectRespVo {
    private String year;
    private String dateStr;
    private Integer totalSubjectNum;
}
