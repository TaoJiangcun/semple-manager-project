package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import com.semple.manager.base.enums.InvoiceDetailEnum;
import com.semple.manager.base.enums.InvoiceTitleType;
import com.semple.manager.base.enums.InvoiceTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/4/25 14:35
 * @description: 小红书开票申请
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("xhs_invoice_approval")
public class XhsInvoiceApproval extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 开票客户 {@link XhsCustomerInfo#getId()}
     */
    private String custId;

    /**
     * 开票主体 {@link XhsRecipientInfo#getReceiptName()}
     */
    private String invoiceSubject;

    /**
     * 开票类型 {@link InvoiceTypeEnum#getCode()}
     */
    private Integer invoiceType;

    /**
     * 开票明细类别 {@link InvoiceDetailEnum#getCode()}
     */
    private Integer invoiceDetail;

    /**
     * 开票抬头ID {@link XhsCustomerPayAcct#getId()}
     */
    private Long invoiceTitleId;

    /**
     * 开票抬头 {@link XhsCustomerPayAcct#getName()}
     */
    private String invoiceTitle;

    /**
     * 开票抬头类型 {@link InvoiceTitleType#getCode()}
     */
    private Integer invoiceTitleType;

    /**
     * 纳税人识别号
     */
    private String tin;

    /**
     * 开户账号或银行卡号
     */
    private String bankNum;

    /**
     * 开户行
     */
    private String openingBank;

    /**
     * 开票邮箱
     */
    private String email;

    /**
     * 开票电话
     */
    private String mobile;

    /**
     * 开票地址
     */
    private String address;

    /**
     * 开票金额
     */
    private BigDecimal amount;

    /**
     * 审批时间
     */
    private Date approvalTime;

    /**
     * 审批编号
     */
    private String approvalCode;

    private String blueInvoiceNumber;

    /**
     * 审批状态code {@link ApprovalStatusEnum#getCode()}
     */
    private String approvalStatusCode;

    /**
     * 申请类型 1先付后开，2先开后付
     */
    private Integer applyType;

    /**
     * 备注
     */
    private String reamark;
}
