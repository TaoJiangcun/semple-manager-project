package com.semple.manager.base.vo.req.ocean;

import com.semple.manager.base.vo.req.PageReqVo;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2026/2/11 10:22
 * @description:
 */
@Data
public class PaymentApplicationPageReqVo extends PageReqVo {

    private String approvalStatusCode;

    private String custId;

    private Integer custTag;

    private String payBankNo;

    private String recipientBankNo;

    private BigDecimal amount;

    private Long id;

    private Long corporateId;
}
