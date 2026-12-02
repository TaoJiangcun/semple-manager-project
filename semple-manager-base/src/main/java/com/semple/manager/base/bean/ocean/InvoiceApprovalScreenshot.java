package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
/**
 * @ClassName InvoiceApprovalScreenShot
 * @Description 开票申请截图
 * @Author aofaming
 * @Date 2024/7/8 17:45
 * @Version 1.0
 */

@Data
public class InvoiceApprovalScreenshot {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long invoiceApprovalId;

    private String screenshotUrl;

    // 飞书关联截图code
    private String feishuFileCode;
}
