package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/***
 * 查询发票
 */
@Data
public class InvoicePayRecordRespVo implements Serializable {

    //id
    private String id;

    private String invoiceId;

    /**
     * 打款记录id
     */
    private String payRecordId;

     //时间
    private String dateTime;

    //类型
    private String dataType;

    //金额
    private BigDecimal amount;
    private String amountStr;

    //客户主体名称
    private String custEntityName;

    //客户主体账号
    private String custEntityNo;

    //公司主体名称
    private String compnayEntituyName;

    //公司主体账号
    private String companyEntityNo;

    //关联审批编号
    private String approvalCode;

    //申请类型 1先付后开，2先开后付
    private String applyType;

    //可开票金额
    private BigDecimal invoiceAmount;
    private String invoiceAmountStr;

    //已选开票金额
    private BigDecimal selectedInvoiceAmount;
    private String selectedInvoiceAmountStr;

    //打款记录开票记录详情
    private List<InvoicePayRecordRespVo> children;

    /**
     * 父id
     */
    private String parentId;
}
