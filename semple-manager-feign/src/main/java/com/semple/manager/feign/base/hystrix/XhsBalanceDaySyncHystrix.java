package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.XhsBalanceDaySyncFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author zengzhewen
 * @date 2026/1/6 16:48
 * @description:
 */
@Component
public class XhsBalanceDaySyncHystrix implements XhsBalanceDaySyncFeignService {

    @Override
    public Result syncData() {
        return Result.error();
    }

    @Override
    public Result receiveData(byte[] data) {
        return Result.error();
    }
}
