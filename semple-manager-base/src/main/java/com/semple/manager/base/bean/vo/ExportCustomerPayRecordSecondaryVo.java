package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/7/24 17:31
 * @description: 二代对公打款导出
 */
@Data
public class ExportCustomerPayRecordSecondaryVo {

    /**
     * 审批状态
     */
    @ExcelColumn(value = 0, title = "审批状态")
    private String approvalStatusCode;

    @ExcelColumn(value = 0, title = "打款属性")
    private String payAttributeStr;
    private Integer payAttribute;

    /**
     * 所属人 （客户打款时显示客户名称，代理商打款时显示代理商名称）
     */
    @ExcelColumn(value = 1, title = "所属人")
    private String showName;

    /**
     * 负责人
     */
    @ExcelColumn(value = 2, title = "负责人")
    private String responseName;

    /**
     * 负责人部门
     */
    @ExcelColumn(value = 3, title = "所属部门")
    private String deptName;

    /**
     * 资金账户
     */
    @ExcelColumn(value = 4, title = "资金账户")
    private String reserveFundName;
    /**
     * 二代打款账户名称
     */
    @ExcelColumn(value = 5, title = "打款账户")
    private String payAcctName;

    /**
     * 二打款账号
     */
    @ExcelColumn(value = 6, title = "打款账号")
    private String payAcctNo;

    /**
     * 打款金额
     */
    @ExcelColumn(value = 7, title = "打款金额")
    private String payAmountStr;
    private BigDecimal payAmount;

    /**
     * 打款时间
     */
    @ExcelColumn(value = 8, title = "打款时间")
    private String receivedTimeStr;
    private Date receivedTime;

    /**
     * 收款账户
     */
    @ExcelColumn(value = 9, title = "收款账户")
    private String receiptName;

    /**
     * 收款账号
     */
    @ExcelColumn(value = 10, title = "收款账号")
    private String bankNo;


    /**
     * 认领人
     */
    @ExcelColumn(value = 12, title = "认领人")
    private String createName;

    /**
     * 认领时间
     */
    @ExcelColumn(value = 13, title = "认领时间")
    private String createTimeStr;
    private Date createTime;
}
