package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author longfei
 * @classname QueryInvoiceRecordRespVo
 * @date 2024-11-17 09:29
 * @description TODO
 */
@Data
public class QueryInvoiceRecordRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String custId;

    private String custName;

    private String invoiceSubject;

//    private String receiptName;

    private Integer invoiceType;

    private Integer invoiceDetail;
    private String invoiceDetailDesc;

    private String invoiceTitle;

    private Integer invoiceTitleType;

    private String tin;

    private String bankNum;

    private String openingBank;

    private String email;

    private String mobile;

    private String address;

    private BigDecimal amount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm" ,timezone = "GMT+8")
    private String createTime;
}
