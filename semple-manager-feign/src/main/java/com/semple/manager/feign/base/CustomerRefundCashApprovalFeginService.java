package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.CustomerRefundCashApprovalHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author longfei
 * @classname CustomerRefundCashApprovalFeginService
 * @date 2024-11-11 14:57
 * @description TODO
 */
@FeignClient( value = "semple-manager-gateway", contextId = "customerRefundCashApprovalFeginService",fallback = CustomerRefundCashApprovalHystrix.class,path = "/api")
public interface CustomerRefundCashApprovalFeginService {
    @GetMapping("/base/customerRefundCashApproval/callback/updateApprovalStatus")
    Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);
}
