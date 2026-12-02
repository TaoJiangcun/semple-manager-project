package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/2/20 9:40
 * @description: 退现金详情
 */
@Data
public class RefundCashApprovalRespVo {

    /**
     * 申请时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;

    /**
     * 申请状态 {link ApprovalStatusEnum}
     */
    private String approvalStatusCode;

    /**
     * 审批时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 申请人
     */
    private String applicantId;
    private String applicantName;

    /**
     * 退款客户
     */
    private String custId;
    private String custName;

    /**
     * 我司打款账户
     */
    private String payBankName;
    /**
     * 账户类型
     */
    private String payBusinessType;
    /**
     * 打款账号
     */
    private String payBankNo;
    /**
     * 开户行
     */
    private String payOpeningBank;

    /**
     * 客户收款账户
     */
    private String recipientName;
    /**
     * 账户类型
     */
    private String recipientBusinessType;
    /**
     * 收款账号
     */
    private String recipientBankNo;
    /**
     * 开户行
     */
    private String recipientBankName;

    /**
     * 资金账户
     */
    private String reserveAcctId;
    private String reserveAcctName;

    /**
     * 退款金额
     */
    private String refundAmount;

    /**
     * 退款原因
     */
    private String reason;


    //=====================红票信息=====================
    /**
     * 发票文件url
     */
    private String files;

    /**
     * 购买方名称
     */
    private String buyerName;

    /**
     * 销售方名称
     */
    private String sellerName;

    /**
     * 明细列表，逗号拼接
     */
    private String items;

    /**
     * 发票号码
     */
    private String invoiceNumber;

    /**
     * 发票金额（正数）
     */
    private String invoiceRedAmount;

    //=====================导出明细=====================

    /**
     * 明细列表
     */
    private List<RefundCashApprovalDetailRespVo> itemList;

}
