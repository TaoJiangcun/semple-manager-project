package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/4/25 14:35
 * @description: 小红书打款—退款记录关联表
 */
@Data
@TableName("xhs_customer_pay_refund_relation")
public class XhsCustomerPayRefundRelation extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 打款记录ID {@link XhsCustomerPayRecord#getId()}
     */
    private String payRecordId;

    /**
     * 退款记录ID {@link XhsCustomerRefundCashApproval#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long refundRecordId;

    /**
     * 拆分明细金额
     */
    private BigDecimal amount;
}
