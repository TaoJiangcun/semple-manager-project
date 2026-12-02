package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年05月13日 10:49
 * @description 提交红票审批
 */
@Data
public class AddRedInvoiceApproval {
    @NotNull(message = "审批类型不能为空")
    private Integer approvalType;
    // 开票方式 1.客户开票 2.我司开票',
    @NotNull(message = "开票方式不能为空")
    private Integer invoiceMethod;

    // 开票金额
    @NotNull(message = "开票金额不能为空")
    @Positive(message = "开票金额必须为正数")
    @Digits(integer = 10, fraction = 2, message = "开票金额格式错误")
    private BigDecimal amount;

    // 原因
    private String reason;
    
    private AddApprovalFilesReqVo voucherUrl;

    // 开票客户
    @NotEmpty(message = "开票客户不能为空")
    private String custId;

    // 开票抬头id
    @NotNull(message = "开票抬头不能为空")
    private Long invoiceTitleId;

    // 开票主体
    @NotEmpty(message = "开票主体不能为空")
    private String invoiceSubject;

    @NotNull(message = "关联蓝票不能为空")
    private Long blueInvoiceId;

}
