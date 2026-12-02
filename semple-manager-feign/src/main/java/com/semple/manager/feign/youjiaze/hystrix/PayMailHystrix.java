package com.semple.manager.feign.youjiaze.hystrix;

import com.semple.manager.feign.youjiaze.MailFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName MailHystrix
 * @Description 邮件feign接口熔断类
 * @Author aofaming
 * @Date 2024/3/22 13:41
 * @Version 1.0
 */
@Component
public class PayMailHystrix implements MailFeignService {

    @Override
    public Result getPayMail() {
        return Result.error();
    }
}
