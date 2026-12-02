package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.AfterPointApplicationFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author zengzhewen
 * @date 2025/8/6 10:13
 * @description: 后返申请
 */
@Component
public class AfterPointApplicationHystrix implements AfterPointApplicationFeignService {

    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
