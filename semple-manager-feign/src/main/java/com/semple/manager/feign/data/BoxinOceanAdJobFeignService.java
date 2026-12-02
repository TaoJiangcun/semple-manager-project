package com.semple.manager.feign.data;

import com.semple.manager.feign.data.hystrix.BoxinOceanAdJobHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @ClassName OceanAdFeignService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/23 15:32
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-data", contextId = "boxinOceanAdJobFeignService",fallback = BoxinOceanAdJobHystrix.class)
public interface BoxinOceanAdJobFeignService {


    @GetMapping("/data/oceanad/boxin/generateAdLog.do")
    public Result generateAdLog();

}
