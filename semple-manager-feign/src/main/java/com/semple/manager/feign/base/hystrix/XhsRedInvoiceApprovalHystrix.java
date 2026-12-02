package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.XhsRedInvoiceApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author feilong
 * @date 2025年05月26日 11:17
 * @description
 */
@Component
public class XhsRedInvoiceApprovalHystrix implements XhsRedInvoiceApprovalFeginService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
