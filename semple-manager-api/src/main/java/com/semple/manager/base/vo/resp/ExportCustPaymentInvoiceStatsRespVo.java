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
public class ExportCustPaymentInvoiceStatsRespVo {
    @ExcelColumn(value = 1, title = "所属客户")
    private String custName;
    @ExcelColumn(value = 2, title = "客户负责人")
    private String responsName;
    @ExcelColumn(value = 3, title = "客户负责人部门")
    private String deptName;
    @ExcelColumn(value = 4, title = "媒介")
    private String mediumName;
    @ExcelColumn(value = 5, title = "商务")
    private String businessName;
    @ExcelColumn(value = 6, title = "累计打款金额")
    private BigDecimal availablePaymentAmount;
    @ExcelColumn(value = 7, title = "累计开票金额")
    private BigDecimal availableInvoiceAmount;
    @ExcelColumn(value = 8, title = "待开票金额")
    private BigDecimal remainingInvoiceAmount;
}
