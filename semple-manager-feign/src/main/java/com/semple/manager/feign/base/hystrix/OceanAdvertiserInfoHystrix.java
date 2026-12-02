package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.OceanAdvertiserInfoFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年06月04日 17:50
 * @description
 */
@Component
public class OceanAdvertiserInfoHystrix implements OceanAdvertiserInfoFeginService {
    @Override
    public Result<String> syncTask() {
        return Result.error();
    }
}
