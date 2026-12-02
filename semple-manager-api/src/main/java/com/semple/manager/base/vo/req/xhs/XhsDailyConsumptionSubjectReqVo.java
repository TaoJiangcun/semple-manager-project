package com.semple.manager.base.vo.req.xhs;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年09月16日 11:13
 * @description
 */
@Data
public class XhsDailyConsumptionSubjectReqVo {
    private Long corporateId;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startDate;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endDate;
    private Integer type;
    private Integer pageIndex;
    private Integer pageSize;
}
