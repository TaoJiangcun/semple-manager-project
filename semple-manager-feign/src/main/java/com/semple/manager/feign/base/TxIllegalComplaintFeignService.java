package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.TxIllegalComplaintHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "semple-manager-gateway", contextId = "txIllegalComplaintFeignService", fallback = TxIllegalComplaintHystrix.class,path = "/api")
public interface TxIllegalComplaintFeignService {

    @GetMapping("/base/tx/illegalComplaintController/sync")
    Result<String> syncIllegalComplaint(@RequestParam(value = "type", required = false)Integer  type);
}
