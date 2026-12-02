package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.AdvancesDelayApprovalHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author longfei
 * @classname AdvancesDelayApprovalFeginService
 * @date 2024-10-25 10:16
 * @description 垫款延期申请回调
 */
@FeignClient( value = "semple-manager-gateway", contextId = "advancesDelayApprovalFeginService",fallback = AdvancesDelayApprovalHystrix.class,path = "/api")
public interface AdvancesDelayApprovalFeginService {
    @GetMapping("/base/advancesDelayApproval/callback/updateApprovalStatus")
    Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);

    @GetMapping("/base/advancesDelayApproval/internal/scheduledTaskCheck")
    Result<Boolean> scheduledTaskCheck(@RequestParam("id") Long id);

}
