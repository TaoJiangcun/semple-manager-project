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
 * @description: 打款—红票记录关联表
 */
@Data
@TableName("customer_pay_red_invoice_relation")
public class CustomerPayRedInvoiceRelation extends BaseEntity{

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 打款记录ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private String payRecordId;

    /**
     * 红票记录ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long redInvoiceId;

    /**
     * 拆分明细金额（正数）
     */
    private BigDecimal amount;
}
