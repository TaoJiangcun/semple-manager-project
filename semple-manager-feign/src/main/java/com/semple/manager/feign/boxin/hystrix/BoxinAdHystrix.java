package com.semple.manager.feign.boxin.hystrix;

import com.semple.manager.feign.boxin.BoxinAdFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName BoxinAdHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/6/21 14:52
 * @Version 1.0
 */
@Component
public class BoxinAdHystrix implements BoxinAdFeignService {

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
