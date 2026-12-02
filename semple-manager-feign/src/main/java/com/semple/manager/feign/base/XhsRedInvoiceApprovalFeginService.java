package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.XhsRedInvoiceApprovalHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient( value = "semple-manager-gateway", contextId = "xhsRedInvoiceApprovalFeginService",fallback = XhsRedInvoiceApprovalHystrix.class,path = "/api")
public interface XhsRedInvoiceApprovalFeginService {
    @GetMapping("/base/xhs/redInvoiceApproval/callback/updateApprovalStatus")
    Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);
}
