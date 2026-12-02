package com.semple.manager.base.vo.req;

import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/2/7 11:53
 * @description: 开票记录分页查询入参
 */
@Data
public class QueryRedInvoiceRecordReqVo {
    /**
     * 公司id
     */
    private Long corporateId;
    /**
     * 客户id
     */
    private String custId;
    private Long invoiceTitleId;
    private String invoiceSubject;
    private String approvalStatusCode;
    private BigDecimal amount;
    private String blueInvoiceNumber;
    private String redInvoiceNum;
    private Long id;
    private String startDay;
    private String endDay;
    /**
     * 分页参数
     */
    private Integer pageIndex;
    /**
     * 分页参数
     */
    private Integer pageSize;
}
