package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author longfei
 * @classname CustomerRefundCashApprovalRespVo
 * @date 2024-11-07 15:42
 * @description 退现金审批列表返回对象
 */
@Data
public class QueryCustomerRefundCashApprovalRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    // 申请人
    private String applicantId;

    private String applicantName;

    // 客户id
    private String custId;

    private String custName;
    // 客户标签
    private String tagStr;

    private String payBankNo;

    private String payBankName;

    private String payOpeningBank;

    private String payBusinessType;

    private String recipientBankNo;

    private String recipientBankName;
    private String recipientName;

    private String recipientBusinessType;

    private BigDecimal amount;

    private String reason;

    private String files;
    private String approvalCode;
    private String approvalStatusCode;
    private String approvalStatusDesc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;

    /**
     * 资金账户
     */
    private String reserveAcctId;
}
