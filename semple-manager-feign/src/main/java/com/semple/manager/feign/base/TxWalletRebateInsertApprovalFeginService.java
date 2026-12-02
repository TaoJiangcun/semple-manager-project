package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.TxWalletRebateInsertApprovalHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient( value = "semple-manager-gateway", contextId = "txWalletRebateInsertApprovalFeginService",fallback = TxWalletRebateInsertApprovalHystrix.class,path = "/api")
public interface TxWalletRebateInsertApprovalFeginService {
    @GetMapping("/base/tx/walletRebateInsertApproval/callback/updateApprovalStatus")
    Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);
}
