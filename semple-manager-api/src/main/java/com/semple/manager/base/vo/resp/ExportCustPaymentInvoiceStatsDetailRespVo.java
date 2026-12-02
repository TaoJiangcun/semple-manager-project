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
public class ExportCustPaymentInvoiceStatsDetailRespVo {
    @ExcelColumn(value = 1,title = "所属客户")
    private String custName;
    @ExcelColumn(value = 2,title = "打款账户")
    private String custEntityName;
    @ExcelColumn(value = 3,title = "打款账号")
    private String custEntityNo;
    @ExcelColumn(value = 4,title = "收款账户")
    private String compnayEntituyName;
    @ExcelColumn(value = 5,title = "收款账号")
    private String companyEntityNo;
    @ExcelColumn(value = 6,title = "打款金额")
    private BigDecimal paymentAmount;
    @ExcelColumn(value = 7,title = "到账时间")
    private String dateTime;
    @ExcelColumn(value = 8,title = "退款金额")
    private BigDecimal refundAmount;
    @ExcelColumn(value = 9,title = "开票金额")
    private BigDecimal availableInvoiceAmount;
    @ExcelColumn(value = 10,title = "待开票金额")
    private BigDecimal remainingInvoiceAmount;


}
