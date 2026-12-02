package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/4/24 10:59
 * @description: 小红书-认领对私打款导出
 */
@Data
public class ExportXhsPrivatePayByClaimRecordVo {
    @ExcelColumn(value = 0, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 1, title = "负责人")
    private String responsName;

    @ExcelColumn(value = 2, title = "打款人")
    private String payUserName;

    @ExcelColumn(value = 3, title = "收款账户")
    private String collectAcctName;

    @ExcelColumn(value = 4, title = "收款账号")
    private String collectAcctNo;

    @ExcelColumn(value = 5, title = "资金账户名称")
    private String reserveFundName;

    @ExcelColumn(value = 6, title = "打款金额")
    private String payAmountStr;

    @ExcelColumn(value = 7, title = "到账时间")
    private String receivedTime;

    @ExcelColumn(value = 8, title = "认领人")
    private String claimBy;

    @ExcelColumn(value = 9, title = "认领时间")
    private String claimTime;
}
