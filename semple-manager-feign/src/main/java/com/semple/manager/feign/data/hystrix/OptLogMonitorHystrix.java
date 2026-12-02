package com.semple.manager.feign.data.hystrix;

import com.semple.manager.feign.data.OptLogMonitorFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

@Component
public class OptLogMonitorHystrix implements OptLogMonitorFeginService {

    @Override
    public Result generateAdLog(String agentType,String  platform) {
        return Result.error();
    }
}
