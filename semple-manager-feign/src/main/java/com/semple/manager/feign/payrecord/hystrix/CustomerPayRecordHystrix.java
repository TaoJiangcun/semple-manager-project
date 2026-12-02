package com.semple.manager.feign.payrecord.hystrix;

import com.semple.manager.feign.payrecord.CustomerPayRecordFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author zengzhewen
 * @date 2025/4/10 14:10
 * @description: 熔断器
 */
@Component
public class CustomerPayRecordHystrix implements CustomerPayRecordFeignService {

    @Override
    public Result<Boolean> syncPayRecordByXYT() {
        return Result.error();
    }
}
