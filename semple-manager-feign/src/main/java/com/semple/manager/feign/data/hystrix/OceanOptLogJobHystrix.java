package com.semple.manager.feign.data.hystrix;

import com.semple.manager.feign.data.OceanOptLogJobFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName OceanOptLogJobHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/6 18:26
 * @Version 1.0
 */
@Component
public class OceanOptLogJobHystrix implements OceanOptLogJobFeignService {

    @Override
    public Result generateAdLog(String agentType, String acctType) {
        return Result.error();
    }
}
