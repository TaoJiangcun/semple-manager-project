package com.semple.manager.out.controller;

import com.semple.manager.out.service.HuaweiOcrService;
import com.semple.manager.out.vo.req.HuaWeiOrcReq;
import com.semple.manager.out.vo.resp.HuaWeiOcrInvoiceDateRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName: HuaWeiOcrController
 * @Description:
 * @Author: qinjing
 * @Date:2024/4/24 17:49
 * @Version: 1.0
 */
@RestController
@RequestMapping("/huawei/ocr/")
@Slf4j
public class HuaWeiOcrController {

    @Autowired
    HuaweiOcrService huaweiOcrService;

    @GetMapping("getToken")
    public void getGetToken() {
        huaweiOcrService.getToken();
    }


    @PostMapping("invoiceDataExtraction")
    public Result<HuaWeiOcrInvoiceDateRespVo> invoiceDataExtraction(@RequestBody HuaWeiOrcReq req) {
        return Result.success(huaweiOcrService.invoiceDataExtraction(req.getImage(), req.getUrl()));
    }
}
