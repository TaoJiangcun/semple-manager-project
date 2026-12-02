package com.semple.manager.feign.report;

import com.semple.manager.feign.report.hystrix.PerformanceHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "semple-manager-gateway", contextId = "performanceFeginService",fallback = PerformanceHystrix.class,path = "/api")
public interface PerformanceFeginService {



    @GetMapping("/report/performance/synCount")
     Result<String> synCount(@RequestParam("corporateId") Long corporateId);
}
