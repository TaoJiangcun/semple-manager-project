package com.semple.manager.feign.boxin.hystrix;

import com.semple.manager.feign.boxin.BoxinWechatFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName BoxinWechatHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/6/21 15:03
 * @Version 1.0
 */
@Component
public class BoxinWechatHystrix implements BoxinWechatFeignService {

    @Override
    public Result clientOpen() {
        return Result.error();
    }
}
