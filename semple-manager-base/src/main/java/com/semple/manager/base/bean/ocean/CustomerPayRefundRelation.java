package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/2/19 10:08
 * @description: 打款—退款记录关联表
 */
@Data
@TableName("customer_pay_refund_relation")
public class CustomerPayRefundRelation extends BaseEntity{

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 打款记录ID
     */
    private String payRecordId;

    /**
     * 退款记录ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long refundRecordId;

    /**
     * 拆分明细金额
     */
    private BigDecimal amount;
}
