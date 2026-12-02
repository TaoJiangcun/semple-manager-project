package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author longfei
 * @classname QueryInvoiceApprovalRespVo
 * @date 2024-11-15 16:30
 * @description TODO
 */
@Data
public class QueryInvoiceApprovalRespVo implements Serializable {
    private String id;

    private String custId;

    private String custName;

    private String invoiceSubject;

    private String receiptName;

    private Integer invoiceType;

    private Integer invoiceDetail;

    private String invoiceDetailDesc;

    private String invoiceTitle;

    private Integer invoiceTitleType;

    private String Tin;

    private String bankNum;

    private String openingBank;

    private String email;

    private String mobile;

    private String address;

    private BigDecimal amount;

    private String approvalCode;

    private String approvalSatusCode;

    private String blueInvoiceNumber;
    // 发票附件
//    private List<String> invoiceApprovalInvoiceFiles;
    // 截图列表
    private List<String> invoiceApprovalScreenshots;

    // 先开后付时使用，1、未关联，2、已关联 0 先付后开无需关联
    private Integer isRelation;

    private Integer blueInvoiceMethod;
    private String blueInvoiceMethodDesc;
    // 打款人
    private String payer;

    // 打款类型
    private Integer invoicePaymentType;
    private String invoicePaymentTypeDesc;
    private List<String> legalEntityCertificates;
    private String reamark;
    private String createUser;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
