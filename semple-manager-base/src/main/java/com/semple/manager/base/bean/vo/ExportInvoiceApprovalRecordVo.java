package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/4/17 16:48
 * @description: 导出开票申请
 */
@Data
public class ExportInvoiceApprovalRecordVo {

    @ExcelColumn(value = 0, title = "审批状态")
    private String approvalSatusCode;

    @ExcelColumn(value = 1, title = "开票客户")
    private String custName;

    @ExcelColumn(value = 2, title = "开票主体")
    private String invoiceSubject;

    @ExcelColumn(value = 3, title = "开票金额")
    private String amountStr;

    @ExcelColumn(value = 4, title = "开票类型")
    private String invoiceTypeStr;

    @ExcelColumn(value = 5, title = "开票明细")
    private String invoiceDetailDesc;

    @ExcelColumn(value = 6, title = "开票抬头")
    private String invoiceTitle;

    @ExcelColumn(value = 7, title = "抬头类型")
    private String invoiceTitleTypeStr;

    @ExcelColumn(value = 8, title = "纳税识别号")
    private String tinNo;

    @ExcelColumn(value = 9, title = "开户账号")
    private String bankNum;

    @ExcelColumn(value = 10, title = "开户行")
    private String openingBank;

    @ExcelColumn(value = 11, title = "邮箱")
    private String email;

    @ExcelColumn(value = 12, title = "电话")
    private String mobile;

    @ExcelColumn(value = 13, title = "地址")
    private String address;

    @ExcelColumn(value = 14, title = "备注")
    private String reamark;

    @ExcelColumn(value = 15, title = "申请人")
    private String createBy;

    @ExcelColumn(value = 16, title = "申请时间")
    private String createTimeStr;

    @ExcelColumn(value = 17, title = "记录id")
    private String id;

    private BigDecimal amount;

    private Integer invoiceType;

    private Integer invoiceDetail;

    private Integer invoiceTitleType;

    private Date createTime;

    private String createUser;

    private String Tin;
}
