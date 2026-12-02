package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.TxWalletRebateUpdateApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年11月07日 17:34
 * @description
 */
@Component
public class TxWalletRebateUpdateApprovalHystrix implements TxWalletRebateUpdateApprovalFeginService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
