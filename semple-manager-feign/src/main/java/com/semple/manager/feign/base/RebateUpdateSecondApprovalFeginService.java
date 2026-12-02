package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.RebateUpdateApprovalFeginHystrix;
import com.semple.manager.feign.base.hystrix.RebateUpdateSecondApprovalFeginHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateUpdateApprovalFeginService
 * @date 2024/8/20
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", contextId = "rebateUpdateSecondApprovalFeginService",fallback = RebateUpdateSecondApprovalFeginHystrix.class,path = "/api")
public interface RebateUpdateSecondApprovalFeginService {
    @GetMapping("/base/rebateUpdateSecondApproval/update/approval")
    Result<String> updateUpdateRebateApproval(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);
}
