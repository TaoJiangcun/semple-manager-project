package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author longfei
 * @classname CustomerRefundCashApproval
 * @date 2024-11-06 18:00
 * @description 客户退现金申请
 */
@Data
public class CustomerRefundCashApproval extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 申请人
    private String applicantId;

    // 客户id
    private String custId;

    private String reserveAcctId;

    /**
     * 我司打款账户id {@link RecipientInfo#getId}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payAccountId;

    private String payBankNo;

    private String payBankName;

    private String payOpeningBank;

    private String payOpeningBankNum;

    private String payBusinessType;

    /**
     * 客户收款账户id {@link CustomerPayAcct#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long recipientAccountId;

    private String recipientBankNo;

    private String recipientBankName;

    private String recipientName;

    private String recipientBusinessType;

    private BigDecimal amount;

    private String reason;

    private String files;
    private String approvalCode;
    private String approvalStatusCode;
    private Date approvalTime;

    /**
     * 红字发票金额
     */
    private BigDecimal redInvoiceAmount;
}
