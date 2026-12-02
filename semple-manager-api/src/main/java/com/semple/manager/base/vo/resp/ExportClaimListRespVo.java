package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2026年02月02日 13:56
 * @description 导出已认领对公打款列表
 */
@Data
public class ExportClaimListRespVo {
    @ExcelColumn(value = 0, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 1, title = "负责人")
    private String responsName;

    @ExcelColumn(value = 2, title = "打款账户")
    private String payAcctName;

    @ExcelColumn(value = 3, title = "打款账号")
    private String payAcctNo;

    @ExcelColumn(value = 4, title = "收款账户")
    private String collectAcctName;

    @ExcelColumn(value = 5, title = "收款账号")
    private String collectAcctNo;

    @ExcelColumn(value = 6, title = "资金账户名称")
    private String reserveFundName;

    @ExcelColumn(value = 7, title = "打款金额")
    private BigDecimal payAmount;

    @ExcelColumn(value = 8, title = "到账时间")
    private String  receivedTime;

    @ExcelColumn(value = 9, title = "打款类型")
    private String bussinessType;

    @ExcelColumn(value = 10, title = "认领人")
    private String claimBy;

    @ExcelColumn(value = 11, title = "认领时间")
    private String claimTime;
}
