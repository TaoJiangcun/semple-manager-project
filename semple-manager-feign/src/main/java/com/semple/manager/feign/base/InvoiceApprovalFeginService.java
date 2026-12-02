package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.InvoiceApprovalHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author longfei
 * @classname InvoiceApprovalFeginService
 * @date 2024-11-15 17:31
 * @description TODO
 */
@FeignClient( value = "semple-manager-gateway", contextId = "invoiceApprovalFeginService",fallback = InvoiceApprovalHystrix.class,path = "/api")
public interface InvoiceApprovalFeginService {
    @GetMapping("/base/invoiceApproval/callback/updateApprovalStatus")
    Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);
}
