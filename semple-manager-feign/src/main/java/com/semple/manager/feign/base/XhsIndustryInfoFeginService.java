package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.AdvertiserAcctHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsIndustryInfoFeginService", fallback = AdvertiserAcctHystrix.class,path = "/api")
public interface XhsIndustryInfoFeginService {
    @GetMapping("/base/xhs/xhsIndustryInfo/syncIndustryInfo")
    Result<String> syncIndustryInfo();
}
