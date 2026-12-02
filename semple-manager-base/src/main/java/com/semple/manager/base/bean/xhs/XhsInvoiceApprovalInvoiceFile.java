package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/4/25 14:35
 * @description: 小红书开票审批管理发票文件
 */
@Data
@TableName("xhs_invoice_approval_invoice_file")
public class XhsInvoiceApprovalInvoiceFile {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 开票记录id {@link XhsInvoiceApproval#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long invoiceId;

    /**
     * 发票下载链接
     */
    private String fileUrl;
}
