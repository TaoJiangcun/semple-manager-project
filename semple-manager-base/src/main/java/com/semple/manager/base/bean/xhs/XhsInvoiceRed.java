package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.base.bean.ocean.BaseEntity;
import com.semple.manager.base.enums.InvoiceRedTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/4/25 14:35
 * @description: 小红书红字发票表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("xhs_invoice_red")
public class XhsInvoiceRed extends BaseEntity {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 发票类型 {@link InvoiceRedTypeEnum}
     */
    private String type;

    /**
     * 发票号码
     */
    private String invoiceNumber;

    /**
     * 购买方名称
     */
    private String buyerName;

    /**
     * 销售方名称
     */
    private String sellerName;

    /**
     * 明细列表，逗号拼接
     */
    private String items;

    /**
     * 发票金额（负数）
     */
    private BigDecimal amount;
    @TableField(exist = false)
    private String amountStr;

    /**
     * 开票日期
     */
    private String issueDate;

    /**
     * 发票文件url
     */
    private String files;

    /**
     * 发票完整数据json
     */
    private String dataJson;

    /**
     * 关联id（扩展字段）
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long relationId;

}
