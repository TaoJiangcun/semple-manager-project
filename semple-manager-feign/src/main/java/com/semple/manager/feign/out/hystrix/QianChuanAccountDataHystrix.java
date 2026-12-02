package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.QianChuanAccountDataFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName: QianChuanAccountDataHystrix
 * @Description:
 * @Author: qinjing
 * @Date:2024/3/22 17:27
 * @Version: 1.0
 */
@Component
public class QianChuanAccountDataHystrix implements QianChuanAccountDataFeignService {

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
