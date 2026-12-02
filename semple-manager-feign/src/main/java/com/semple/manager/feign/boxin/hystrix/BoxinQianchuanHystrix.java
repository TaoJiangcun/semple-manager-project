package com.semple.manager.feign.boxin.hystrix;

import com.semple.manager.feign.boxin.BoxinQianchuanFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName BoxinQianchuanHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/6/21 14:59
 * @Version 1.0
 */
@Component
public class BoxinQianchuanHystrix implements BoxinQianchuanFeignService {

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
