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
 * @description: 小红书开票申请记录截图
 */
@Data
@TableName("xhs_invoice_approval_screenshot")
public class XhsInvoiceApprovalScreenshot {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 开票记录id {@link XhsInvoiceApproval#getId()}
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long invoiceApprovalId;

    /**
     * 截图地址
     */
    private String screenshotUrl;

    /**
     * 飞书文件标识码
     */
    private String feishuFileCode;
}
