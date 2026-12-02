package com.semple.manager.feign.youjiaze;

import com.semple.manager.feign.youjiaze.hystrix.UgzWechatHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @ClassName UgzWechatFeignService
 * @Description 优嘉泽企业微信
 * @Author aofaming
 * @Date 2024/4/29 17:56
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-youjiaze", contextId = "UgzWechatFeignService",fallback = UgzWechatHystrix.class)
public interface UgzWechatFeignService {


    @GetMapping("/out/wechat/clientOpen.do")
    Result clientOpen();
}
