package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.HuaWeiOcrHystrix;
import com.semple.manager.out.vo.req.HuaWeiOrcReq;
import com.semple.manager.out.vo.resp.HuaWeiOcrInvoiceDateRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "semple-manager-gateway", contextId = "huaWeiOcrFeignService", fallback = HuaWeiOcrHystrix.class,path = "/api")
public interface HuaWeiOcrFeignService {
    @PostMapping("/out/huawei/ocr/invoiceDataExtraction")
    Result<HuaWeiOcrInvoiceDateRespVo> invoiceDataExtraction(@RequestBody HuaWeiOrcReq req);
}
