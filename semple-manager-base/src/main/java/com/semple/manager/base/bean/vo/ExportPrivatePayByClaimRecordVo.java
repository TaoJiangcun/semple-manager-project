package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/3/31 11:52
 * @description: 认领打款-对私导出
 */
@Data
public class ExportPrivatePayByClaimRecordVo {

    @ExcelColumn(value = 0, title = "所属客户")
    private String custName;

    @ExcelColumn(value = 1, title = "负责人")
    private String responsName;

    @ExcelColumn(value = 2, title = "打款人")
    private String payAcctName;

    @ExcelColumn(value = 3, title = "打款金额")
    private String payAmountStr;

    @ExcelColumn(value = 4, title = "补充金额")
    private String extraAmountStr;

    @ExcelColumn(value = 5, title = "补充原因")
    private String reason;

    @ExcelColumn(value = 6, title = "打款账号")
    private String payAcctNo;

    @ExcelColumn(value = 7, title = "收款账户")
    private String collectAcctName;

    @ExcelColumn(value = 8, title = "收款账号")
    private String collectAcctNo;

    @ExcelColumn(value = 9, title = "资金账户")
    private String reserveFundName;

    @ExcelColumn(value = 10, title = "打款时间")
    private String receivedTime;

    @ExcelColumn(value = 11, title = "认领人")
    private String claimBy;

    @ExcelColumn(value = 12, title = "认领时间")
    private String claimTime;

    /**
     * 审核状态 (1:待审核 2:已审核 3:已驳回)
     */
    @ExcelColumn(value = 13, title = "审核状态")
    private String approvalStatusStr;
    private Integer approvalStatus;

    @ExcelColumn(value = 14, title = "记录ID")
    private String id;
}
