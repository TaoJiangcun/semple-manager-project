package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.XhsHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "semple-manager-gateway", contextId = "xhsFeignService",fallback = XhsHystrix.class,path = "/api")
public interface XhsFeignService {
    @GetMapping("/out/xhs/getToken")
    Result<String> getToken(@RequestParam("appId") String appId);
}
