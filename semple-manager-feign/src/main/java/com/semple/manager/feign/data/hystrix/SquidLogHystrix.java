package com.semple.manager.feign.data.hystrix;

import com.semple.manager.feign.data.SquidLogFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

@Component
public class SquidLogHystrix implements SquidLogFeginService {

    @Override
    public Result countSquidLog() {
        return Result.error();
    }


    @Override
    public Result countYesterDayUserLog() {
        return Result.error();
    }
}
