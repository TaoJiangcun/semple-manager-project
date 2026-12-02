package com.semple.manager.feign.youjiaze;


import com.semple.manager.feign.youjiaze.hystrix.PayMailHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @ClassName MailFeignService
 * @Description 邮件feign接口
 * @Author aofaming
 * @Date 2024/3/22 13:40
 * @Version 1.0
 */

@FeignClient(value = "semple-manager-youjiaze", contextId = "mailFeignService", fallback = PayMailHystrix.class)
public interface MailFeignService {


    @GetMapping("/out/mail/getPayMail.do")
    Result getPayMail();
}
