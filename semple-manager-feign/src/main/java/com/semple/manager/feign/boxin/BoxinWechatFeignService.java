package com.semple.manager.feign.boxin;

import com.semple.manager.feign.boxin.hystrix.BoxinWechatHystrix;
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
@FeignClient(value = "semple-manager-boxin", contextId = "boxinWechatFeignService",fallback = BoxinWechatHystrix.class)
public interface BoxinWechatFeignService {


    @GetMapping("/boxin/wechat/clientOpen.do")
    Result clientOpen();
}
