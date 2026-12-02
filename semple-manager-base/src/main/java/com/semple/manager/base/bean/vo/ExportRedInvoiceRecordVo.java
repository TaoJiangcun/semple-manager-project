package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author longfei
 * @classname ExportInvoiceRecordVo
 * @date 2024-11-19 16:26
 * @description TODO
 */
@Data
public class ExportRedInvoiceRecordVo implements Serializable {
    @ExcelColumn(value = 0, title = "记录id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 开票方式 1.客户开票 2.我司开票',
    @ExcelColumn(value = 1, title = "开票方式")
    private String invoiceMethod;

    // 开票金额
    @ExcelColumn(value = 2, title = "记录id")
    private BigDecimal amount;
    @ExcelColumn(value = 3, title = "开票原因")
    private String reason;
    @ExcelColumn(value = 4, title = "客户名称")
    private String custName;
    // 开票抬头类型 1.企业 2.个人
    @ExcelColumn(value = 5, title = "抬头类型")
    private String invoiceTitleType;

    // 开票主体
    @ExcelColumn(value = 6, title = "开票主体")
    private String invoiceSubject;

    // 开票抬头
    @ExcelColumn(value = 7, title = "开票抬头")
    private String invoiceTitle;

    // 纳税人识别号
    @ExcelColumn(value = 8, title = "纳税识别号")
    private String tin;

    // 开户账号或银行卡号
    @ExcelColumn(value = 9, title = "开户账号")
    private String bankNum;

    // 开户银行
    @ExcelColumn(value = 10, title = "开户行")
    private String openingBank;
    @ExcelColumn(value = 11, title = "红票编号")
    private String redInvoiceNum;
    @ExcelColumn(value = 12, title = "蓝票编号")
    private String blueInvoiceNumber;
    @ExcelColumn(value = 13, title = "审批状态")
    private String approvalStatusCode;
    @ExcelColumn(value = 14, title = "申请人")
    private String createBy;

    @ExcelColumn(value = 15, title = "开票时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm" ,timezone = "GMT+8")
    private String createTime;
}
