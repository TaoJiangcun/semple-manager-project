package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.MessageGroupInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(value = "semple-manager-gateway", contextId = "oceanAdvertiserInfoFeginService", fallback = MessageGroupInfoHystrix.class,path = "/api")
public interface OceanAdvertiserInfoFeginService {
    @GetMapping("/base/oceanAdvertiserInfo/sync/task")
    Result<String> syncTask();
}
