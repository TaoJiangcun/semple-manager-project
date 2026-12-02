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
 * @classname QueryCustomerRefundCashRespVo
 * @date 2024-11-07 17:38
 * @description TODO
 */
@Data
public class QueryCustomerRefundCashRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    // 客户id
    private String custId;

    private String custName;
    // 客户负责人id
    private String responsName;

    private String responsDept;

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

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date approvalTime;
}
