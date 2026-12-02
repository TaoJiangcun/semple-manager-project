package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.AdvancesApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * @author longfei
 * @classname AdvancesApprovalFeginHystrix
 * @date 2024-10-24 17:36
 * @description TODO
 */
@Component
public class AdvancesApprovalHystrix implements AdvancesApprovalFeginService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }

    @Override
    public Result<Boolean> scheduledTaskCheck(Long id) {
        return Result.error();
    }

    @Override
    public Result<Boolean> updateAdvancesUsedAmount(String reserveAcctId, BigDecimal amount, BigDecimal tranAmount,String updateBy) {
        return Result.error();
    }

    @Override
    public Result<Boolean> updateEffectiveStatusById(Long id) {
        return Result.error();
    }
}
