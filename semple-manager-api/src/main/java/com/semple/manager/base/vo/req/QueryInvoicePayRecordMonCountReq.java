package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author feilong
 * @date 2025年02月21日 10:26
 * @description 查询可开票金额按月统计请求参数
 */
@Data
public class QueryInvoicePayRecordMonCountReq {
    //  统计月份
    private List<String> month;
    // 客户id
    @NotEmpty(message = "客户id不能为空")
    private String custId;
    // 开票抬头
    @NotNull(message = "开票抬头不能为空")
    private Long invoiceTitleId;
    // 开票主体
    @NotEmpty(message = "开票主体不能为空")
    private String invoiceSubject;

    private String payer;
}
