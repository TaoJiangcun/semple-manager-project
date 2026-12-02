package com.semple.manager.feign.base.hystrix;

import com.semple.manager.feign.base.XhsCustomerRefundCashApprovalFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @author longfei
 * @classname CustomerRefundCashApprovalHystrix
 * @date 2024-11-11 14:58
 * @description TODO
 */
@Component
public class XhsCustomerRefundCashApprovalHystrix implements XhsCustomerRefundCashApprovalFeginService {
    @Override
    public Result<Boolean> updateApprovalStatus(String approvalCode, String approvalStatus) {
        return Result.error();
    }
}
