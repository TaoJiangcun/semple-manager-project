package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.AdAccountDataFeignService;
import com.semple.manager.feign.out.OceanAdFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName: AdAccountDataHystrix
 * @Description:
 * @Author: qinjing
 * @Date:2024/3/22 16:36
 * @Version: 1.0
 */
@Component
public class AdAccountDataHystrix implements AdAccountDataFeignService {

    @Override
    public Result thatDay() {
        return Result.error();
    }
    @Override
    public Result lastThreeMonths() {
        return Result.error();
    }
    @Override
    public Result deleteDayOne() {
        return Result.error();
    }
}
