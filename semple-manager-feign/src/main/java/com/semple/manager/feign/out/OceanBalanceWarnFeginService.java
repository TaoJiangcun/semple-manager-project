package com.semple.manager.feign.out;


import com.semple.manager.feign.out.hystrix.OceanBalanceWarnHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "semple-manager-gateway", contextId = "oceanBalanceWarnFeginService", fallback = OceanBalanceWarnHystrix.class, path = "/api")
public interface OceanBalanceWarnFeginService {



    @GetMapping("/out/ocean/balance/warn/agentBalanceWarn")
    public Result agentBalanceWarn(@RequestParam("corporateId") Long corporateId);
}
