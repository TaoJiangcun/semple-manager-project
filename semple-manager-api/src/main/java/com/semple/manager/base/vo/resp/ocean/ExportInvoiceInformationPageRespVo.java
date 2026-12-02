package com.semple.manager.base.vo.resp.ocean;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/2/10 15:40
 * @description:
 */
@Data
public class ExportInvoiceInformationPageRespVo {

    @ExcelColumn(title = "排名", value = 1)
    private String custName;

    @ExcelColumn(title = "发票抬头", value = 2)
    private String invoiceTitle;

    @ExcelColumn(title = "抬头类型", value = 3)
    private String invoiceTitleTypeStr;
    private Integer invoiceTitleType;

    @ExcelColumn(title = "纳税识别号", value = 4)
    private String tin;

    @ExcelColumn(title = "开户账号", value = 5)
    private String bankNum;

    @ExcelColumn(title = "开户行", value = 6)
    private String openingBank;

    @ExcelColumn(title = "开票邮箱", value = 7)
    private String email;

    @ExcelColumn(title = "开票电话", value = 8)
    private String mobile;

    @ExcelColumn(title = "开票地址", value = 9)
    private String address;
}
