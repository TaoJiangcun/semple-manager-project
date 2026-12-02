package com.semple.manager.base.bean.vo;


import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExportServiceSettleRecordVo {

    @ExcelColumn(title = "审批状态", value = 0)
    private String approvalStatusDes;


    @ExcelColumn(title = "所属客户", value = 0)
    private String custName;

    @ExcelColumn(title = "客户标签", value = 0)
    private String tagStr;

    @ExcelColumn(title = "负责人", value = 0)
    private String responsName;

    @ExcelColumn(title = "负责人部门", value = 0)
    private String deptName;


    @ExcelColumn(title = "结算时间", value = 0)
    private String settleTime;

    @ExcelColumn(title = "账户ID", value = 0)
    private Integer advCount;


    @ExcelColumn(title = "服务费总额", value = 0)
    private BigDecimal totalAmount;

    @ExcelColumn(title = "资金账户", value = 0)
    private String reserveFundName;


    @ExcelColumn(title = "备注", value = 0)
    private String remark;

    @ExcelColumn(title = "提交人", value = 0)
    private String submitPersonName;

    @ExcelColumn(title = "提交时间", value = 0)
    private String submitTime;

}
