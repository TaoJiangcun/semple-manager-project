package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author longfei
 * @classname CustomerInvoiceInformatio
 * @date 2024-11-14 10:14
 * @description TODO
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CustomerInvoiceInformatio extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String custId;
    private Integer invoiceTitleType;
    //开票抬头ID（客户打款账户ID）
    private String invoiceTitleId;
    private String invoiceTitle;
    private String tin;
    private String bankNum;
    private String openingBank;
    private String email;
    private String mobile;
    private String address;
}
