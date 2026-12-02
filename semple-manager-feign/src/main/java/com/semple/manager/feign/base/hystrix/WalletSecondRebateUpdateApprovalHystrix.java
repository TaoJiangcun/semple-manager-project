package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.WalletSecondRebateUpdateApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author zengzhewen
 * @since 2025-12-29
 */
@Component
public class WalletSecondRebateUpdateApprovalHystrix implements WalletSecondRebateUpdateApprovalFeginService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
