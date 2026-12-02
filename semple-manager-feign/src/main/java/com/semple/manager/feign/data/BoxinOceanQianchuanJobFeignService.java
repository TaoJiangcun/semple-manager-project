package com.semple.manager.feign.data;

import com.semple.manager.feign.data.hystrix.BoxinOceanQianchuanHystrix;
import com.semple.manager.feign.out.hystrix.OceanQianchuanHystrix;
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
@FeignClient(value = "semple-manager-data", contextId = "boxinOceanQianchuanJobFeignService",fallback = BoxinOceanQianchuanHystrix.class)
public interface BoxinOceanQianchuanJobFeignService {


    @GetMapping("/data/oceanqianchuan/boxin/generateAdLog.do")
    public Result generateAdLog() ;
}
