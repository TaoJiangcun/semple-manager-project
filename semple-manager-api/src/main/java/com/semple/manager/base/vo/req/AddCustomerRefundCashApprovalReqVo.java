package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author longfei
 * @classname AddCustomerRefundCashApprovalReqVo
 * @date 2024-11-06 18:13
 * @description 添加退现金审批
 */
@Data
public class AddCustomerRefundCashApprovalReqVo {
    @NotNull(message = "审批类型不能为空")
    private Integer approvalType;
    // 客户id
    @NotBlank(message = "退款客户不可为空")
    private String custId;

    @NotNull(message = "公司打款账户不可为空")
    private Long payAcctId;

    @NotNull(message = "客户收款账户不可为空")
    private Long recipientAcctId;

    @NotNull(message = "退款金额不可为空")
    private BigDecimal amount;
    @NotBlank(message = "退款原因为必填")
    private String reason;

    private BigDecimal redInvoiceAmount;

    private AddApprovalFilesReqVo file;
}
