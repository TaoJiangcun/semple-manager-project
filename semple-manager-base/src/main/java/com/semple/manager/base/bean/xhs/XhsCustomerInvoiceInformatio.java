package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author zengzhewen
 * @date 2025/4/25 14:35
 * @description: 小红书客户开票信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("xhs_customer_invoice_informatio")
public class XhsCustomerInvoiceInformatio extends BaseEntity implements Serializable {

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 所属客户 {@link XhsCustomerInfo#getId()}
     */
    private String custId;

    /**
     * 开票抬头类型 1.企业, 2个人
     */
    private Integer invoiceTitleType;

    /**
     * 开票抬头 {@link XhsCustomerPayAcct#getName()}
     */
    private String invoiceTitle;

    /**
     * 开票抬头ID {@link XhsCustomerPayAcct#getId()}
     */
    private String invoiceTitleId;

    /**
     * 纳税人识别号
     */
    private String tin;

    /**
     * 银行卡号
     */
    private String bankNum;

    /**
     * 开户行
     */
    private String openingBank;

    /**
     * 开票邮箱
     */
    private String email;

    /**
     * 开票电话
     */
    private String mobile;

    /**
     * 开票地址
     */
    private String address;
}
