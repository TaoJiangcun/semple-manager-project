package com.semple.manager.feign.data.hystrix;

import com.semple.manager.feign.data.SempleOceanAdJobFeignService;
import com.semple.manager.feign.data.YoujiazeOceanAdJobFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName OceanAdJobHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/23 15:34
 * @Version 1.0
 */
@Component
public class YoujiazeOceanAdJobHystrix implements YoujiazeOceanAdJobFeignService {

    @Override
    public Result generateAdLog() {
        return Result.error();
    }
}
