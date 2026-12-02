package com.semple.manager.out.service;


import com.semple.manager.out.vo.resp.HuaWeiOcrInvoiceDateRespVo;

/**
 * @ClassName: HuaweiOcrService
 * @Description:
 * @Author: qinjing
 * @Date:2024/4/24 19:30
 * @Version: 1.0
 */
public interface HuaweiOcrService {

    String getToken();

     /**
       * @author feilong
       * @date 2026/1/16 16:25
      * @param data  base64图片数据
      * @param url   图片url date和url不能同时为空二选一
      * @return 解析发票结果
       * @description
       */
     HuaWeiOcrInvoiceDateRespVo invoiceDataExtraction(String data, String url);
}
