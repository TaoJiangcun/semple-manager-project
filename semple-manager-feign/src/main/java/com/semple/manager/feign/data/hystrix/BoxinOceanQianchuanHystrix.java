package com.semple.manager.feign.data.hystrix;

import com.semple.manager.feign.data.BoxinOceanQianchuanJobFeignService;
import com.semple.manager.feign.data.SempleOceanQianchuanJobFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName OceanQianchuanHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/23 15:34
 * @Version 1.0
 */
@Component
public class BoxinOceanQianchuanHystrix implements BoxinOceanQianchuanJobFeignService {


    @Override
    public Result generateAdLog() {
        return Result.error();
    }
}
