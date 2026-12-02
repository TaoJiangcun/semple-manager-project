package com.semple.manager.payrecord.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.payrecord.bean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zengzhewen
 * @date 2025/3/17 17:42
 * @description: 小红书客户打款账户
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xhs_customer_pay_acct")
public class XhsCustomerPayAcct extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 所属客户 {@link XhsCustomerInfo#getId()}
     */
    private String custId;

    /**
     * 所属备款账户 {@link XhsCustomerReserveAcct#getId()}
     */
    private String reserveFundId;

    /**
     * 打款账户类型 {@link XhsCustomerReserveAcct#getBusinessType()}
     */
    private String businessType;

    /**
     * 打款账户名称
     */
    private String name;

    /**
     * 银行卡卡号
     */
    private String bankNo;

    /**
     * 银行卡名称
     */
    private String bankName;

    /**
     * 开户行行号
     */
    private String bankCode;
}
