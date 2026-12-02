package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.XhsInvoiceApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author longfei
 * @classname InvoiceApprovalHystrix
 * @date 2024-11-15 17:31
 * @description TODO
 */
@Component
public class XhsInvoiceApprovalHystrix implements XhsInvoiceApprovalFeginService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
