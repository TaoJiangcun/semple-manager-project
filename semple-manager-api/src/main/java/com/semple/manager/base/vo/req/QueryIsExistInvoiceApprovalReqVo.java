package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * @author feilong
 * @date 2025年02月20日 18:28
 * @description
 */
@Data
public class QueryIsExistInvoiceApprovalReqVo {
    @NotBlank(message = "开票客户不能为空")
    private String custId;
    @NotBlank(message = "开票主体不能为空")
    private String invoiceSubject;
    @NotNull(message = "开票抬头不能为空")
    private Long invoiceTitleId;
}
