package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.AgentInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @ClassName AgentInfoFeignService
 * @Description
 * @Author aofaming
 * @Date 2024/8/14 14:05
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "agentInfoFeignService", fallback = AgentInfoHystrix.class,path = "/api")
public interface AgentInfoFeignService {


    @GetMapping("/base/agentInfo/queryByPlatformIdAndAgentType")
    Result<List<Long>> queryByPlatformIdAndAgentType(@RequestParam("platformId") String platformId, @RequestParam("agentType") Integer agentType);
}
