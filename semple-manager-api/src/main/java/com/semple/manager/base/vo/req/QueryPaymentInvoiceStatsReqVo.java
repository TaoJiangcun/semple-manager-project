package com.semple.manager.base.vo.req;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2026年03月02日 15:07
 * @description
 */
@Data
public class QueryPaymentInvoiceStatsReqVo {
    private Long corporateId;
    private String custId;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endTime;
    private List<String> custIds;
    private Integer pageIndex;
    private Integer pageSize;
}
