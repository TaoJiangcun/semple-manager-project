package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.SynApprovalStatusFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName SynApprovalStatusHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/29 17:15
 * @Version 1.0
 */
@Component
public class SynApprovalStatusHystrix implements SynApprovalStatusFeignService {

    @Override
    public Result synFeishuApprovalStatus() {
        return Result.error();
    }
}
