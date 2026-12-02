package com.semple.manager.feign.youjiaze.hystrix;

import com.semple.manager.feign.youjiaze.AdFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName AdHystrix
 * @Description 巨量广告fegin接口熔断类
 * @Author aofaming
 * @Date 2024/3/21 18:46
 * @Version 1.0
 */
@Component
public class AdHystrix implements AdFeignService {


    @Override
    public Result batchRefreshToken() {
        return Result.error();
    }

    @Override
    public Result updateScheduleTime() {
        return Result.error();
    }

    @Override
    public Result generateAdLog() {
        return Result.error();
    }

    @Override
    public Result queryTransferResult() {
        return Result.error();
    }
}
