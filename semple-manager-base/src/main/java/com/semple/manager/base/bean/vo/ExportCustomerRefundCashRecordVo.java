package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author longfei
 * @classname ExportCustomerRefundCashRecordVo
 * @date 2024-11-08 14:42
 * @description TODO
 */
@Data
public class ExportCustomerRefundCashRecordVo implements Serializable {
    @ExcelColumn(title = "退款编号", value = 0)
    private Long id;
    // 客户id
    @ExcelColumn(title = "客户编号", value = 1)
    private String custId;
    @ExcelColumn(title = "退款客户", value = 2)
    private String custName;
    // 客户负责人id
    @ExcelColumn(title = "客户负责人", value = 3)
    private String responsName;
    @ExcelColumn(title = "客户负责人部门", value = 4)
    private String responsDept;
    @ExcelColumn(title = "我司打款账号", value = 5)
    private String payBankNo;
    @ExcelColumn(title = "我司打款银行", value = 6)
    private String payBankName;
    @ExcelColumn(title = "我司打款开户行", value = 7)
    private String payOpeningBank;
    @ExcelColumn(title = "我司打款业务类型", value = 8)
    private String payBusinessType;
    @ExcelColumn(title = "客户收款银行账号", value = 9)
    private String recipientBankNo;
    @ExcelColumn(title = "客户收款银行名称", value = 10)
    private String recipientBankName;
    @ExcelColumn(title = "客户收款账户名称", value = 12)
    private String recipientName;
    @ExcelColumn(title = "客户收款业务类型", value = 13)
    private String recipientBusinessType;
    @ExcelColumn(title = "退款金额", value = 14)
    private BigDecimal amount;
    @ExcelColumn(title = "退款原因", value = 15)
    private String reason;
}
