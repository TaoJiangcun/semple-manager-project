package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author longfei
 * @classname ExportInvoiceRecordVo
 * @date 2024-11-19 16:26
 * @description TODO
 */
@Data
public class ExportInvoiceRecordVo implements Serializable {
    @ExcelColumn(value = 0, title = "客户Id")
    private String custId;

    @ExcelColumn(value = 1, title = "客户名称")
    private String custName;

    @ExcelColumn(value = 2, title = "开票主题")
    private String invoiceSubject;

    @ExcelColumn(value = 3, title = "开票类型")
    private String invoiceType;

    @ExcelColumn(value = 4, title = "开票明细")
    private String invoiceDetailDesc;

    @ExcelColumn(value = 5, title = "开票抬头")
    private String invoiceTitle;

    @ExcelColumn(value = 6, title = "抬头类型")
    private String invoiceTitleType;

    @ExcelColumn(value = 7, title = "纳税人识别号")
    private String tin;

    @ExcelColumn(value = 8, title = "开户账号")
    private String bankNum;

    @ExcelColumn(value = 9, title = "开户银行")
    private String openingBank;

    @ExcelColumn(value = 10, title = "开票邮箱")
    private String email;

    @ExcelColumn(value = 11, title = "开票电话")
    private String mobile;

    @ExcelColumn(value = 12, title = "开票地址")
    private String address;

    @ExcelColumn(value = 13, title = "开票金额")
    private BigDecimal amount;

    @ExcelColumn(value = 14, title = "开票时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm" ,timezone = "GMT+8")
    private String createTime;
}
