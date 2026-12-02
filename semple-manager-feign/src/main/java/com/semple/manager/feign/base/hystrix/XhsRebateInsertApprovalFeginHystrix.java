package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.XhsRebateInsertApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年03月26日 15:21
 * @description
 */
@Component
public class XhsRebateInsertApprovalFeginHystrix implements XhsRebateInsertApprovalFeginService {
    @Override
    public Result<String> approvalCallback(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
