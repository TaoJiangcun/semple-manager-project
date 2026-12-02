package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author feilong
 * @date 2026年01月19日 15:38
 * @description 提交付款申请
 */
@Data
public class SubmitPaymentApplicationApproval {
    @NotNull(message = "客户收款账户不可为空")
    private Long payAcctId;

    @NotBlank(message = "资金账户不可为空")
    private String customerReserveAcctId;

    @NotNull(message = "我司付款账户不可为空")
    private Long recipientAcctId;
    @NotBlank(message = "所属客户不可为空")
    private String custId;

    @NotNull(message = "付款金额不可为空")
    private BigDecimal amount;

    // 税点
    private BigDecimal taxPoint;

    // 实付金额
    private BigDecimal actualAmount;

    @NotBlank(message = "付款原因不可为空")
    private String reason;

    // 发票信息
    private AddApprovalFilesReqVo file;
    // 关联合同id
    @NotNull(message = "合同信息不可为空")
    private List<Long> contractIds;
}
