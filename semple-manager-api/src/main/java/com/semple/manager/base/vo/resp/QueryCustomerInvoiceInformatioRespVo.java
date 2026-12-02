package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author longfei
 * @classname QueryCustomerInvoiceInformatioRespVo
 * @date 2024-11-14 14:07
 * @description TODO
 */
@Data
public class QueryCustomerInvoiceInformatioRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String custId;
    private String custName;
    private Integer invoiceTitleType;
    private String invoiceTitle;
    private String invoiceTitleId;
    private String tin;
    private String bankNum;
    private String openingBank;
    private String email;
    private String mobile;
    private String address;
    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private String createTime;
}
