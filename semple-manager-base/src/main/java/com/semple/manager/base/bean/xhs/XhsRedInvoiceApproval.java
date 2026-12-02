package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年05月13日 9:19
 * @description 小红书红票审批
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class XhsRedInvoiceApproval extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    // 开票方式 1.客户开票 2.我司开票',
    private Integer invoiceMethod;

    // 开票金额
    private BigDecimal amount;

    // 原因
    private String reason;


    private String custId;

    // 开票抬头关联id
    private Long invoiceTitleId;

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
    private String approvalCode;
    private String approvalStatusCode;
    private Date approvalTime;
}
