package com.semple.manager.feign.report.hystrix;

import com.semple.manager.feign.report.PerformanceFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

@Component
public class PerformanceHystrix implements PerformanceFeginService {

    @Override
    public Result<String> synCount(Long corporateId) {
        return Result.error();
    }
}
