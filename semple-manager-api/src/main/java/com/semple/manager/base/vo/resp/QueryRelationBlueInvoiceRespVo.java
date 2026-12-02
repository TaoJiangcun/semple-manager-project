package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年05月14日 10:52
 * @description 关联蓝票信息
 */
@Data
public class QueryRelationBlueInvoiceRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date applicationTime;

    // 蓝票开票金额
    private BigDecimal amount;

    // 蓝票编号
    private String blueInvoiceNumber;

    // 红票可用额度
    private BigDecimal remainingRedInvoiceAmount;

    // 开票主体
    private String invoiceSubject;

    // 开票抬头
    private String invoiceTitle;

}
