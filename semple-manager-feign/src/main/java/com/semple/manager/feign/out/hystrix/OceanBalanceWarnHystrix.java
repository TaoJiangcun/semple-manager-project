package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.OceanBalanceWarnFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

@Component
public class OceanBalanceWarnHystrix implements OceanBalanceWarnFeginService {


    @Override
    public Result agentBalanceWarn(Long corporateId) {
        return Result.error();
    }
}
