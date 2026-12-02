package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.RebateInsertSecondApprovalFeginHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateInsertApprovalService
 * @date 2024/8/20
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", contextId = "rebateInsertSecondApprovalFeginService",fallback = RebateInsertSecondApprovalFeginHystrix.class,path = "/api")
public interface RebateInsertSecondApprovalFeginService {
    @GetMapping("/base/rebateInsertSecondApproval/updateRebateApproval")
    Result<String> updateInsertRebateApproval(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);
}
