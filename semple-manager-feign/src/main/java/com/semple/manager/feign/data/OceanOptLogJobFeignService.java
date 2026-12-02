package com.semple.manager.feign.data;

import com.semple.manager.feign.data.hystrix.BoxinOceanAdJobHystrix;
import com.semple.manager.feign.data.hystrix.OceanOptLogJobHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @ClassName OceanOptLogJobFeignService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/6 18:24
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-data", contextId = "oceanOptLogJobFeignService",fallback = OceanOptLogJobHystrix.class)
public interface OceanOptLogJobFeignService {


    @GetMapping("/data/ocean/generateAdLog.do")
    Result generateAdLog(@RequestParam("agentType") String agentType, @RequestParam("acctType") String acctType);
}
