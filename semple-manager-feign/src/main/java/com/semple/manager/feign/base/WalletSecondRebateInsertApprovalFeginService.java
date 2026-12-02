package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.WalletSecondRebateInsertApprovalHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zengzhewen
 * @since 2025-12-29
 */
@FeignClient(value = "semple-manager-gateway", contextId = "walletSecondRebateInsertApprovalFeginService", fallback = WalletSecondRebateInsertApprovalHystrix.class, path = "/api")
public interface WalletSecondRebateInsertApprovalFeginService {

    @GetMapping("/base/walletSecond/rebateInsert/approval/callback/updateApprovalStatus")
    Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);
}
