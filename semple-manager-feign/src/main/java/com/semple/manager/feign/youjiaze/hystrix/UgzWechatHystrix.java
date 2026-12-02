package com.semple.manager.feign.youjiaze.hystrix;

import com.semple.manager.feign.youjiaze.UgzWechatFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName UgzWechatHystrix
 * @Description 优嘉泽企业微信
 * @Author aofaming
 * @Date 2024/4/29 17:57
 * @Version 1.0
 */
@Component
public class UgzWechatHystrix implements UgzWechatFeignService {

    @Override
    public Result clientOpen() {
        return Result.error();
    }
}
