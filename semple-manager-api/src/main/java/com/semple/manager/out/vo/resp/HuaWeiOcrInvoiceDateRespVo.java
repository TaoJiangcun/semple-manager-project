package com.semple.manager.out.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2026年01月21日 11:12
 * @description 华为OCR发票识别响应
 */
@Data
public class HuaWeiOcrInvoiceDateRespVo {

    private String title; // 增值税发票标题

    private String type; // 增值税发票类型

    private String number; // 发票号码

    private String buyerName; // 买方名称

    private String buyerId; // 买方纳税人识别号

    private String sellerName; // 卖方名称

    private String sellerId; // 卖方纳税人识别号

    private String subtotalAmount; // 合计金额

    private String subtotalTax; // 合计税额

    private String total; // 价税合计金额


}
