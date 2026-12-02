package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/3/31 11:52
 * @description: 对私打款
 */
@Data
public class ExportPrivatePayRecordVo {

    @ExcelColumn(value = 0, title = "打款时间")
    private String receivedTimeStr;

    @ExcelColumn(value = 1, title = "打款人")
    private String payAcctName;

    @ExcelColumn(value = 2, title = "打款账号")
    private String payAcctNo;

    @ExcelColumn(value = 3, title = "打款金额")
    private String payAmountStr;

    @ExcelColumn(value = 4, title = "收款账户")
    private String collectAcctName;

    @ExcelColumn(value = 5, title = "收款账号")
    private String collectAcctNo;

    @ExcelColumn(value = 6, title = "认领人")
    private String claimBy;

    @ExcelColumn(value = 7, title = "认领时间")
    private String claimTimeStr;

    @ExcelColumn(value = 8, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 9, title = "审核状态")
    private String approvalStatusStr;
}
