package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.MessageDateFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName: MessageDateHystrix
 * @Description:
 * @Author: qinjing
 * @Date:2024/4/11 15:33
 * @Version: 1.0
 */
@Component
public class MessageDateHystrix implements MessageDateFeignService {
    @Override
    public Result adRealTimeDataOverview() {
        return Result.error();
    }
    @Override
    public Result qianchuanRealTimeDataOverview() {
        return Result.error();
    }
}
