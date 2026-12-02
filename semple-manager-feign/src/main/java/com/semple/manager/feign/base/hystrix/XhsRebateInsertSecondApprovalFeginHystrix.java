package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.XhsRebateInsertSecondApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年03月26日 15:21
 * @description
 */
@Component
public class XhsRebateInsertSecondApprovalFeginHystrix implements XhsRebateInsertSecondApprovalFeginService {
    @Override
    public Result<String> approvalCallback(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
