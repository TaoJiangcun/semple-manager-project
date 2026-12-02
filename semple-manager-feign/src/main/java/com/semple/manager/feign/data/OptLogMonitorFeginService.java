package com.semple.manager.feign.data;


import com.semple.manager.feign.data.hystrix.OptLogMonitorHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "semple-manager-data", contextId = "optLogMonitorFeginService",fallback = OptLogMonitorHystrix.class)
public interface OptLogMonitorFeginService {

    @GetMapping("/data/optlog/monitor/generateAdLog")
    Result generateAdLog(@RequestParam("agentType") String agentType,@RequestParam("platform") String  platform);
}
