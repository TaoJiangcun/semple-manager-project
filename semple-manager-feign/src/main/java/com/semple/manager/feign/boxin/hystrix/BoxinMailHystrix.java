package com.semple.manager.feign.boxin.hystrix;

import com.semple.manager.feign.boxin.BoxinMailFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName BoxinMailHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/6/21 14:57
 * @Version 1.0
 */
@Component
public class BoxinMailHystrix implements BoxinMailFeignService {
    @Override
    public Result getPayMail() {
        return Result.error();
    }
}
