package com.semple.manager.feign.payrecord.hystrix;

import com.semple.manager.base.vo.req.GetPayMailReqVo;
import com.semple.manager.feign.payrecord.XhsMailFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName MailHystrix
 * @Description 邮件feign接口熔断类
 * @Author aofaming
 * @Date 2024/3/22 11:48
 * @Version 1.0
 */
@Component
public class XhsMailHystrix implements XhsMailFeignService {

    @Override
    public Result getPayMail(GetPayMailReqVo getPayMailReqVo) {
        return Result.error();
    }
}
