package com.semple.manager.base.vo.resp.ocean;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2026年01月22日 15:36
 * @description
 */
@Data
public class ExportPaymentApplicationRespVo {

    @ExcelColumn(title = "审批状态", value = 1)
    private String approvalStatusStr;
    private String approvalStatusCode;

    @ExcelColumn(title = "所属客户", value = 2)
    private String custName;

    @ExcelColumn(title = "客户标签", value = 3)
    private String tagStr;

    @ExcelColumn(title = "付款账户", value = 4)
    private String payBankName;

    @ExcelColumn(title = "账户类型", value = 5)
    private String payBusinessType;

    @ExcelColumn(title = "付款账号", value = 6)
    private String payBankNo;

    @ExcelColumn(title = "付款开户行", value = 7)
    private String payOpeningBank;

    @ExcelColumn(title = "收款账户", value = 8)
    private String recipientName;

    @ExcelColumn(title = "账户类型", value = 9)
    private String recipientBusinessType;

    @ExcelColumn(title = "收款账号", value = 10)
    private String recipientBankNo;

    @ExcelColumn(title = "收款开户行", value = 11)
    private String recipientBankName;

    @ExcelColumn(title = "资金账户", value = 12)
    private String reserveAcctName;

    @ExcelColumn(title = "付款金额", value = 13)
    private String amountStr;
    private BigDecimal amount;

    @ExcelColumn(title = "税点", value = 14)
    private String pointStr;
    private BigDecimal taxPoint;

    @ExcelColumn(title = "实付金额", value = 15)
    private String payAmountStr;
    private BigDecimal actualAmount;

    @ExcelColumn(title = "付款事由", value = 16)
    private String paymentCause;

    @ExcelColumn(title = "合同信息", value = 17)
    private String contractInfo;
    private String archivedFiles;

    @ExcelColumn(title = "申请人", value = 18)
    private String createBy;

    @ExcelColumn(title = "申请时间", value = 19)
    private String approvalTimeStr;
    private Date approvalTime;

}
