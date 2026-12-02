package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2026年03月02日 14:35
 * @description
 */
@Data
public class ExportCustInvoiceStatsDetailRespVo {
    @ExcelColumn(value = 1, title = "审批状态")
    private String approvalSatusDesc;
    @ExcelColumn(value = 2, title = "开票客户")
    private String custName;
    @ExcelColumn(value = 3, title = "开票方式")
    private String blueInvoiceMethodDesc;
    @ExcelColumn(value = 4, title = "开票主体")
    private String invoiceSubject;
    @ExcelColumn(value = 5, title = "开票金额")
    private BigDecimal invoiceAmount;
    @ExcelColumn(value = 6, title = "开票类型")
    private String invoiceTypeDesc;
    @ExcelColumn(value = 7, title = "开票明细")
    private String invoiceDetailDesc;
    @ExcelColumn(value = 8, title = "开票抬头")
    private String invoiceTitle;
    @ExcelColumn(value = 9, title = "抬头类型")
    private String invoiceTitleTypeDesc;
    @ExcelColumn(value = 10, title = "纳税人识别号")
    private String tin;
    @ExcelColumn(value = 11, title = "开户账号")
    private String bankNum;
    @ExcelColumn(value = 12, title = "开户行")
    private String openingBank;



}
