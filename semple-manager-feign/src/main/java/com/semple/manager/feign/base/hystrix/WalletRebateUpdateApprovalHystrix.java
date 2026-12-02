package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.WalletRebateUpdateApprovalFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年03月10日 9:42
 * @description
 */
@Component
public class WalletRebateUpdateApprovalHystrix implements WalletRebateUpdateApprovalFeignService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
