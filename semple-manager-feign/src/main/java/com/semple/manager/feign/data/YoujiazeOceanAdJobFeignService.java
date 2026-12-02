package com.semple.manager.feign.data;

import com.semple.manager.feign.data.hystrix.SempleOceanAdJobHystrix;
import com.semple.manager.feign.data.hystrix.YoujiazeOceanAdJobHystrix;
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
@FeignClient(value = "semple-manager-data", contextId = "youjiazeOceanAdJobFeignService",fallback = YoujiazeOceanAdJobHystrix.class)
public interface YoujiazeOceanAdJobFeignService {


    @GetMapping("/data/oceanad/youjiaze/generateAdLog.do")
    public Result generateAdLog();

}
