package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.AgentInfoFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @ClassName AgentInfoHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/14 14:06
 * @Version 1.0
 */
@Component
public class AgentInfoHystrix implements AgentInfoFeignService {
    @Override
    public Result<List<Long>> queryByPlatformIdAndAgentType(String platformId, Integer agentType) {
        return Result.error();
    }
}
