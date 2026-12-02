package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/4/17 16:48
 * @description: 导出红票申请
 */
@Data
public class ExportRedInvoiceApprovalRecordVo {

    @ExcelColumn(value = 0, title = "审批状态")
    private String approvalStatusCode;

    @ExcelColumn(value = 1, title = "开票客户")
    private String custName;

    @ExcelColumn(value = 2, title = "开票方式")
    private String invoiceMethod;

    @ExcelColumn(value = 3, title = "开票金额")
    private String amountStr;

    @ExcelColumn(value = 4, title = "开票原因")
    private String reason;

    @ExcelColumn(value = 5, title = "开票主体")
    private String invoiceSubject;

    @ExcelColumn(value = 6, title = "开票抬头")
    private String invoiceTitle;

    @ExcelColumn(value = 7, title = "抬头类型")
    private String invoiceTitleTypeStr;

    @ExcelColumn(value = 8, title = "纳税识别号")
    private String tin;

    @ExcelColumn(value = 9, title = "开户账号")
    private String bankNum;

    @ExcelColumn(value = 10, title = "开户行")
    private String openingBank;

    @ExcelColumn(value = 12, title = "红票编号")
    private String redInvoiceNum;
    @ExcelColumn(value = 13, title = "关联蓝票编号")
    private String blueInvoiceNumber;
    @ExcelColumn(value = 14, title = "申请人")
    private String createBy;

    @ExcelColumn(value = 15, title = "申请时间")
    private String createTimeStr;

    @ExcelColumn(value = 16, title = "记录id")
    private Long id;

    private Date  createTime;

    private BigDecimal amount;
    private Integer invoiceTitleType;

}
