package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/2/21 17:52
 * @description: 发票详情导出
 */
@Data
public class InvoiceDetailExportRespVo {


    /**
     * 序号
     */
    @ExcelColumn(title = "序号", value = 0)
    private String no;

    /**
     * 时间
     */
    @ExcelColumn(title = "时间", value = 1)
    private String createTime;

    /**
     * 类型 打款|退现金|开票|红票
     */
    @ExcelColumn(title = "类型", value = 2)
    private String type;

    /**
     * 金额（分正负）
     */
    @ExcelColumn(title = "金额", value = 3)
    private String amount;

    /**
     * 客户主体
     */
    @ExcelColumn(title = "打款账户", value = 4)
    private String recipientName;
    /**
     * 客户主体账号
     */
    @ExcelColumn(title = "打款账号", value = 5)
    private String recipientBankNo;

    /**
     * 我司主体
     */
    @ExcelColumn(title = "收款账户", value = 6)
    private String payBankName;

    /**
     * 我司主体账号
     */
    @ExcelColumn(title = "收款账号", value = 7)
    private String payBankNo;

    /**
     * 关联式审批单
     */
    @ExcelColumn(title = "关联式审批单", value = 8)
    private String approvalCode;

    /**
     * 可开票
     */
    @ExcelColumn(title = "可开票", value = 9)
    private String invoiceAmount;

    /**
     * 已选开票金额
     */
    @ExcelColumn(title = "已选开票金额", value = 10)
    private String selectedInvoiceAmount;

    @ExcelColumn(title = "蓝票编号", value = 11)
    private String blueInvoiceNumber;
}
