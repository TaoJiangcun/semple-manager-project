package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2026年01月22日 15:36
 * @description
 */
@Data
public class QueryPaymentApplicationApprovalRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String custId;

    private String custName;

    private String tagStr;

    private Long payAccountId;

    private String payBankNo;

    private String payBankName;

    private String payOpeningBank;

    private String payOpeningBankNum;
    private String payBusinessType;

    private Long recipientAccountId;

    private String recipientBankNo;

    private String recipientBankName;

    private String recipientName;

    private String recipientBusinessType;
    private String reserveAcctId;
    private String reserveAcctName;

    private BigDecimal amount;

    // 税点
    private BigDecimal taxPoint;

    // 实付金额
    private BigDecimal actualAmount;

    // 付款原因
    private String paymentCause;

    private String contractIds;
    // 合同归档文件
    private String archivedFiles;
    private String invoiceFile;
    //  发票号码
    private String invoiceNum;
    private String approvalCode;
    private String approvalStatusCode;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date approvalTime;

    private String createBy;

}
