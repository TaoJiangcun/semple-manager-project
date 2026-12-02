package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.TxWalletRebateInsertApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年11月07日 17:29
 * @description
 */
@Component
public class TxWalletRebateInsertApprovalHystrix implements TxWalletRebateInsertApprovalFeginService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
