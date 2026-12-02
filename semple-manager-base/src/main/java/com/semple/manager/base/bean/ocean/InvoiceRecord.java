package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author longfei
 * @classname InvoiceRecord
 * @date 2024-11-15 16:16
 * @description TODO
 */
@Data
public class InvoiceRecord extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String custId;

    private String invoiceSubject;

    private Integer invoiceType;

    private Integer invoiceDetail;

    private String invoiceTitle;

    private Integer invoiceTitleType;

    private String tin;

    private String bankNum;

    private String openingBank;

    private String email;

    private String mobile;

    private String address;

    private BigDecimal amount;

    private String approvalId;
}
