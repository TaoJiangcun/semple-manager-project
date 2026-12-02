package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.TxAccountViolationDetailsHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "semple-manager-gateway", contextId = "txAccountViolationDetailsFeginService", fallback = TxAccountViolationDetailsHystrix.class,path = "/api")
public interface TxAccountViolationDetailsFeginService {
    @GetMapping("/base/tx/accountViolationDetails/sync")
    Result<String> syncAccountViolationDetails(@RequestParam(value ="type", required = false )Integer type);
}
