package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * @author longfei
 * @classname AddCustomerInvoiceInformatioReqVo
 * @date 2024-11-14 10:41
 * @description 新增开票信息
 */
@Data
public class AddCustomerInvoiceInformatioReqVo {
    @NotBlank(message = "所属客户不可为空")
    private String custId;

    @NotNull(message = "抬头类型不可为空")
    private Integer invoiceTitleType;

    private String invoiceTitle;

    private String invoiceTitleId;

    @NotBlank(message = "纳税人识别号不可为空")
    private String tin;

    @NotBlank(message = "开户账号不可为空")
    private String bankNum;

    @NotBlank(message = "开户行不可为空")
    private String openingBank;

    @NotBlank(message = "邮箱不可为空")
    private String email;

    private String mobile;

    private String address;
}
