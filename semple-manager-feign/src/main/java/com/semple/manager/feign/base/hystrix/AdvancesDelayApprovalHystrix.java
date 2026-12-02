package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.AdvancesDelayApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author longfei
 * @classname AdvancesDelayApprovalHystrix
 * @date 2024-10-25 10:19
 * @description TODO
 */
@Component
public class AdvancesDelayApprovalHystrix implements AdvancesDelayApprovalFeginService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }

    @Override
    public Result<Boolean> scheduledTaskCheck(Long id) {
        return Result.error();
    }
}
