package com.semple.manager.feign.youjiaze.hystrix;

import com.semple.manager.feign.youjiaze.QianchuanFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName QianchuanHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/3/21 17:33
 * @Version 1.0
 */
@Component
public class QianchuanHystrix implements QianchuanFeignService {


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
