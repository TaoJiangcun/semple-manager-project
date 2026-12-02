package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/8/5 18:05
 * @description:
 */
@Data
public class ExportAfterPointApplicationVo {

    /**
     * 审核状态编码 {link ApprovalStatusEnum}
     */
    @ExcelColumn(value = 0, title = "审核状态")
    private String approvalStatusStr;

    /**
     * 平台ID
     */
    @ExcelColumn(value = 1, title = "所属平台")
    private String platformName;

    /**
     * 客户列表
     */
    @ExcelColumn(value = 2, title = "所属客户")
    private String customerNames;

    /**
     * 结算周期
     */
    @ExcelColumn(value = 3, title = "结算周期")
    private String settlementDay;


    /**
     * 合计消耗
     */
    @ExcelColumn(value = 4, title = "合计消耗")
    private String totalConsumeStr;
    private BigDecimal totalConsume;

    /**
     * 后返政策
     */
    @ExcelColumn(value = 5, title = "后返政策")
    private String afterPolicyStr;
    private BigDecimal afterPolicy;

    /**
     * 后返金额
     */
    @ExcelColumn(value = 6, title = "后返金额")
    private String afterAmountStr;
    private BigDecimal afterAmount;

    /**
     * 结算方式
     */
    @ExcelColumn(value = 7, title = "结算方式")
    private String paymentMethodStr;

    /**
     * 备注
     */
    @ExcelColumn(value = 8, title = "备注")
    private String remark;

    /**
     * 提交人
     */
    @ExcelColumn(value = 9, title = "提交人")
    private String createName;

    /**
     * 提交时间
     */
    @ExcelColumn(value = 10, title = "提交时间")
    private String createTimeStr;


}
