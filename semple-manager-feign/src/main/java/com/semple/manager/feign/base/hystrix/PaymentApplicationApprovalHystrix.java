package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.PaymentApplicationApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2026年01月27日 10:54
 * @description
 */
@Component
public class PaymentApplicationApprovalHystrix implements PaymentApplicationApprovalFeginService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
