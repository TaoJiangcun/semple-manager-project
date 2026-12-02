package com.semple.manager.base.vo.req;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年06月24日 14:52
 * @description
 */
@Data
public class QueryTxHistoryRebateInfoExportReqVo {
    private Long corporateId;
    private Long advertiserId;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endTime;
    private Integer pageIndex;
    private Integer pageSize;
}
