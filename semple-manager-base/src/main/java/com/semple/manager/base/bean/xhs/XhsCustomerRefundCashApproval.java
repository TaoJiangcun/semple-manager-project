package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.bean.ocean.SysUser;
import com.semple.manager.base.enums.ApprovalStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/4/25 14:35
 * @description: 小红书客户退现金申请
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("xhs_customer_refund_cash_approval")
public class XhsCustomerRefundCashApproval extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 申请人 {@link SysUser#getId()}
     */
    private String applicantId;

    /**
     * 客户id {@link XhsCustomerInfo#getId()}
     */
    private String custId;

    /**
     * 资金账户id {@link XhsCustomerReserveAcct#getId()}
     */
    private String reserveAcctId;

    /**
     * 我司打款账户id {@link XhsRecipientInfo#getId}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payAccountId;

    /**
     * 公司打款账号 {@link XhsRecipientInfo#getBankCardNum()}
     */
    private String payBankNo;

    /**
     * 公司打款账户名称 {@link XhsRecipientInfo#getReceiptName()}
     */
    private String payBankName;

    /**
     * 公司打款开户行 {@link XhsRecipientInfo#getOpeningBank()}
     */
    private String payOpeningBank;

    /**
     * 公司打款开户行号 {@link XhsRecipientInfo#getOpeningBankNum()}
     */
    private String payOpeningBankNum;

    /**
     * 打款类型
     * BaseConstant.BUSINESS_TYPE_BUSINESS 对公
     * BaseConstant.BUSINESS_TYPE_CONSUMER 对公
     */
    private String payBusinessType;

    /**
     * 客户收款账户id {@link XhsCustomerPayAcct#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long recipientAccountId;

    /**
     * 收款银行卡号 {@link XhsCustomerPayAcct#getName()}
     */
    private String recipientBankNo;

    /**
     * 收款银行名称 {@link XhsCustomerPayAcct#getName()}
     */
    private String recipientBankName;

    /**
     * 收款账户名称 {@link XhsCustomerPayAcct#getName()}
     */
    private String recipientName;

    /**
     * 收款类型
     * BaseConstant.BUSINESS_TYPE_BUSINESS 对公
     * BaseConstant.BUSINESS_TYPE_CONSUMER 对公
     */
    private String recipientBusinessType;

    /**
     * 退款金额
     */
    private BigDecimal amount;

    /**
     * 退款原因
     */
    private String reason;

    /**
     *
     */
    private String files;

    /**
     * 审批code
     */
    private String approvalCode;

    /**
     * 审批状态 {@link ApprovalStatusEnum#getCode()}
     */
    private String approvalStatusCode;

    /**
     * 审批时间
     */
    private Date approvalTime;

}
