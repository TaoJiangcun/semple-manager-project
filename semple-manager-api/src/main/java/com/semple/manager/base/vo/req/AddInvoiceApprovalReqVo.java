package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author longfei
 * @classname AddInvoiceApprovalReqVo
 * @date 2024-11-15 09:35
 * @description 开票审批新增
 */
@Data
public class AddInvoiceApprovalReqVo implements Serializable {
    @NotNull(message = "审批类型不能为空")
    private Integer approvalType;

    @NotBlank(message = "开票客户不能为空")
    private String custId;

    @NotBlank(message = "开票主体不能为空")
    private String invoiceSubject;

    @NotNull(message = "开票方式不能为空")
    private Integer blueInvoiceMethod;

    @NotNull(message = "开票类型不能为空")
    private Integer invoiceType;

    @NotNull(message = "开票明细不能为空")
    private Integer invoiceDetail;

    @NotNull(message = "开票抬头不能为空")
    private Long invoiceTitleId;

    // 打款人
    private String payer;

    // 打款类型
    private Integer invoicePaymentType;

    // 申请类型 1先付后开，2先开后付
    @NotNull(message = "开票申请类型不能为空")
    private Integer applyType;

    // 先开后付金额
    private BigDecimal amount;

    // 备注
    private String reamark;

    private List<AddCustomerPayInvoiceRelationReq> paymentRelationReqList;

    // 附件列表
    private AddApprovalFilesReqVo file;

    // 开票统计类型 1.按金额 2.按月份
    private Integer countType;

    // 关联合同id
    private List<Long> contractId;

    // 法人证件
    private AddApprovalFilesReqVo legalEntityCertificates;

    // 合同说明
    private String contractRemarks;

}
