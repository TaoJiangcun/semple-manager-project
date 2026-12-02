package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.ContractApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年11月20日 17:44
 * @description
 */
@Component
public class ContractApprovalHystrix implements ContractApprovalFeginService {
    @Override
    public Result<String> taskCheck() {
        return Result.error();
    }

    @Override
    public Result<String> syncContractApprovalInfo(Long corporateId, String instanceCode, String approvalCode) {
        return Result.error();
    }
}
