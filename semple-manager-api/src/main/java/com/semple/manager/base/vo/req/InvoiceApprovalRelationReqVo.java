package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class InvoiceApprovalRelationReqVo implements Serializable {


    @NotNull(message = "发票id不能为空")
    private Long invoiceId;

    private List<AddCustomerPayInvoiceRelationReq> list;
}
