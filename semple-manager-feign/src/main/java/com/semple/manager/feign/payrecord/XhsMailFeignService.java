package com.semple.manager.feign.payrecord;

import com.semple.manager.base.vo.req.GetPayMailReqVo;
import com.semple.manager.feign.payrecord.hystrix.XhsMailHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @ClassName MailFeignService
 * @Description 邮件feign接口
 * @Author aofaming
 * @Date 2024/3/22 11:44
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsMailFeignService", fallback = XhsMailHystrix.class,path = "/api")
public interface XhsMailFeignService {


    @PostMapping("/payrecord/xhs/customer/paymail/getPayMail")
    Result getPayMail(@RequestBody GetPayMailReqVo getPayMailReqVo);
}
