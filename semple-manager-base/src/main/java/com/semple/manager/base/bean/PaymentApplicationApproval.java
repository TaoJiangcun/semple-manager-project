package com.semple.manager.base.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2026年01月16日 13:41
 * @description 付款申请
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PaymentApplicationApproval extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long corporateId;

    private String custId;

    private Long payAccountId;

    private String payBankNo;

    private String payBankName;

    private String payOpeningBank;

    private String payOpeningBankNum;

    private String payBusinessType;

    private Long recipientAccountId;

    private String recipientBankNo;

    private String recipientBankName;

    private String recipientName;

    private String recipientBusinessType;

    private String reserveAcctId;

    private BigDecimal amount;
    // 税点
    private BigDecimal taxPoint;

    // 实付金额
    private BigDecimal actualAmount;
    // 付款原因
    private String paymentCause;

    private String contractIds;

    //  发票号码
    private String invoiceNum;

    private String invoiceFile;

    private String approvalCode;
    private String approvalStatusCode;
    private Date approvalTime;
}
