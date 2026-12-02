package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2026年02月03日 9:58
 * @description
 */
@Data
public class ExportCustomerRefundCashRespVo {
    private String approvalStatusCode;
    @ExcelColumn(value = 0, title = "审批状态")
    private String approvalStatusDesc;

    @ExcelColumn(value = 1, title = "退款客户")
    private String custName;

    @ExcelColumn(value = 2, title = "客户标签")
    private String tagStr;

    @ExcelColumn(value = 3, title = "打款账户")
    private String payBankName;

    @ExcelColumn(value = 4, title = "打款账号")
    private String payBankNo;

    @ExcelColumn(value = 5, title = "开户行")
    private String payOpeningBank;

    private String payBusinessType;
    @ExcelColumn(value = 6, title = "打款账户类型")
    private String payBusinessTypeDesc;

    @ExcelColumn(value = 7, title = "收款账户")
    private String recipientName;
    @ExcelColumn(value = 8, title = "收款账号")
    private String recipientBankNo;
    @ExcelColumn(value = 9, title = "开户行")
    private String recipientBankName;
    @ExcelColumn(value = 10, title = "收款账户类型")
    private String recipientBusinessTypeDesc;
    private String recipientBusinessType;

    @ExcelColumn(value = 11, title = "退款金额")
    private BigDecimal amount;

    @ExcelColumn(value = 12, title = "退款原因")
    private String reason;
    @ExcelColumn(value = 13, title = "申请人")
    private String applicantName;

    private Date createTime;
    @ExcelColumn(value = 14, title = "申请时间")
    private String createTimeDesc;

}
