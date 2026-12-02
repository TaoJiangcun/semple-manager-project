package com.semple.manager.base.bean.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author longfei
 * @classname InvoiceApproval
 * @date 2024-11-14 18:43
 * @description TODO
 */
@Data
public class InvoiceApproval extends BaseEntity implements Serializable {
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String custId;

    private String invoiceSubject;

    private Integer invoiceType;

    // 蓝票开票方式
    private Integer blueInvoiceMethod;

    private Integer invoiceDetail;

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

    private Date approvalTime;

    private String approvalCode;

    private String approvalStatusCode;

    // 申请类型 1先付后开，2先开后付
    private Integer applyType;

    // 先开后付时使用，1、未关联，2、已关联 0 先付后开无需关联
    private Integer isRelation;

    // 关联合同id
    private String contractId;

    // 合同说明
    private String contractRemarks;
    // 蓝票发票号码
    private String blueInvoiceNumber;

    // 备注
    private String reamark;
    // 打款人
    private String payer;

    // 打款类型
    private Integer invoicePaymentType;
}
