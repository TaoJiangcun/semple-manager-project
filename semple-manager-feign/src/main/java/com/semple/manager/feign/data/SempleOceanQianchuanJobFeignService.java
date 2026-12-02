package com.semple.manager.feign.data;

import com.semple.manager.feign.data.hystrix.SempleOceanQianchuanHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @ClassName OceanQianchuanFeignService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/23 15:33
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-data", contextId = "sempleOceanQianchuanJobFeignService",fallback = SempleOceanQianchuanHystrix.class)
public interface SempleOceanQianchuanJobFeignService {


    @GetMapping("/data/oceanqianchuan/semple/generateAdLog.do")
    public Result generateAdLog() ;
}
