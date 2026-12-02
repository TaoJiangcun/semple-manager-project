package com.semple.manager.feign.data;

import com.semple.manager.feign.data.hystrix.SempleOceanQianchuanHystrix;
import com.semple.manager.feign.data.hystrix.SquidLogHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(value = "semple-manager-data", contextId = "squidLogFeginService",fallback = SquidLogHystrix.class)
public interface SquidLogFeginService {




    @GetMapping("/data/squid/log/countUserLog")
    Result countSquidLog();




    @GetMapping("/data/squid/log/countYesterDayUserLog")
    Result countYesterDayUserLog();
}
