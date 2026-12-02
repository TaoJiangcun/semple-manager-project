package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.WalletSecondRebateInsertApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author zengzhewen
 * @since 2025-12-29
 */
@Component
public class WalletSecondRebateInsertApprovalHystrix implements WalletSecondRebateInsertApprovalFeginService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
