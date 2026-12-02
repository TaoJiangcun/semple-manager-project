package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年02月21日 14:43
 * @description
 */
@Data
public class QueryInvoiceApprovalDetailRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String custName;

    private String custId;

    private String invoiceSubject;

    private String invoiceSubjectToken;

    private Integer invoiceType;

    private Integer invoiceDetail;

    private String invoiceDetailDesc;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long invoiceTitleId;
    private String invoiceTitle;

    private Integer invoiceTitleType;

    private String tin;

    private String bankNum;

    private String openingBank;

    private String email;

    private String mobile;

    private String address;

    private BigDecimal amount;

    private BigDecimal redInvoiceAmount;

    private String redInvoiceId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    private String approvalCode;

    private String approvalStatusCode;

    private String blueInvoiceNumber;

    // 申请类型 1先付后开，2先开后付
    private Integer applyType;

    // 备注
    private String reamark;

    //创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    //申请人名称
    private String approvalUser;

    // 截图凭证url
    private List<String> invoiceApprovalScreenshots;
    // 关联合同id
    private String contractId;
    // 合同说明
    private String contractRemarks;
    private Integer blueInvoiceMethod;
    private String blueInvoiceMethodDesc;
    // 打款人
    private String payer;

    // 打款类型
    private Integer invoicePaymentType;
    private String invoicePaymentTypeDesc;
    private List<String> legalEntityCertificates;

    private List<InvoiceContractInfo> invoiceContractInfoList;
}
