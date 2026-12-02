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
 * @date 2025年05月14日 18:10
 * @description 红票开票详情
 */
@Data
public class QueryRedInvoiceApprovalDetailRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 开票方式 1.客户开票 2.我司开票',
    private Integer invoiceMethod;

    // 开票金额
    private BigDecimal amount;

    // 原因
    private String reason;

    private String custName;


    // 开票抬头类型 1.企业 2.个人
    private Integer invoiceTitleType;

    // 开票主体
    private String invoiceSubject;

    // 开票抬头
    private String invoiceTitle;

    // 纳税人识别号
    private String tin;

    // 开户账号或银行卡号
    private String bankNum;

    // 开户银行
    private String openingBank;

    private String redInvoiceNum;
    private String blueInvoiceNumber;
    private String approvalCode;
    private String approvalStatusCode;
    private List<String> voucherUrls;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date blueApprovalTime;
    private BigDecimal blueAmount;
    private String blueInvoiceSubject;
    private String blueInvoiceTitle;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date approvalTime;

    private String createBy;
}
