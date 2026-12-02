package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.XhsRebateUpdateApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年03月26日 15:27
 * @description
 */
@Component
public class XhsRebateUpdateApprovalFeginHystrix implements XhsRebateUpdateApprovalFeginService {
    @Override
    public Result<String> approvalCallback(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
