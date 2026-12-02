package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.OceanConsumeReportSyncFeignHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/6/17 18:31
 * @description: 查询巨量消耗
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "oceanConsumeReportSyncFeignService", fallback = OceanConsumeReportSyncFeignHystrix.class, path = "/api")
public interface OceanConsumeReportSyncFeignService {

    /**
     * 同步巨量消耗数据
     * @param dayStr 查询日期，格式 yyyy-MM-dd
     * @return
     */
    @GetMapping("/base/ocean/consume/syncData")
    Result syncData(@RequestParam("dayStr") String dayStr);

    /**
     * 近期轮巡同步巨量消耗数据。
     *
     * @return 实际触发同步的日期列表
     */
    @GetMapping("/base/ocean/consume/syncRecentData")
    Result<List<String>> syncRecentData();

}
