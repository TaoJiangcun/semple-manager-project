package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.AdvancesApprovalHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

/**
 * @author longfei
 * @classname AdvancesApprovalFeginService
 * @date 2024-10-24 17:33
 * @description 垫款审批接口
 */
@FeignClient( value = "semple-manager-gateway", contextId = "advancesApprovalFeginService",fallback = AdvancesApprovalHystrix.class,path = "/api")
public interface AdvancesApprovalFeginService {
    @GetMapping("/base/advancesApproval/callback/updateApprovalStatus")
    Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);


    @GetMapping("/base/advancesApproval/internal/scheduledTaskCheck")
    Result<Boolean> scheduledTaskCheck(@RequestParam("id") Long id);


    @GetMapping("/base/advancesApproval/updateAdvancesUsedAmount")
    Result<Boolean> updateAdvancesUsedAmount(@RequestParam("reserveAcctId") String reserveAcctId, @RequestParam("amount") BigDecimal amount, @RequestParam("tranAmount") BigDecimal tranAmount,@RequestParam(value = "updateBy",required = false) String updateBy);

    @GetMapping("/base/advancesApproval/updateEffectiveStatusById")
    Result<Boolean> updateEffectiveStatusById(@RequestParam("id") Long id);
}
