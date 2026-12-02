package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.ContractAssociationApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2026年02月10日 9:13
 * @description
 */
@Component
public class ContractAssociationApprovalHystrix implements ContractAssociationApprovalFeginService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
