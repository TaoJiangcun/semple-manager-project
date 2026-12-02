package com.semple.manager.feign.boxin;


import com.semple.manager.feign.boxin.hystrix.BoxinMailHystrix;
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

@FeignClient(value = "semple-manager-boxin", contextId = "boxinMailFeignService", fallback = BoxinMailHystrix.class)
public interface BoxinMailFeignService {


    @GetMapping("/boxin/mail/getPayMail.do")
    Result getPayMail();
}
