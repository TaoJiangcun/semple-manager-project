package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.XhsFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年11月21日 10:08
 * @description
 */
@Component
public class XhsHystrix implements XhsFeignService {
    @Override
    public Result<String> getToken(String appId) {
        return Result.error();
    }
}
