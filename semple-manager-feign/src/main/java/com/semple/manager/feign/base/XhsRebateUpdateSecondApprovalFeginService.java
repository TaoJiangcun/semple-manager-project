package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.XhsRebateUpdateApprovalFeginHystrix;
import com.semple.manager.feign.base.hystrix.XhsRebateUpdateSecondApprovalFeginHystrix;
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
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsRebateUpdateSecondApprovalFeginService",fallback = XhsRebateUpdateSecondApprovalFeginHystrix.class,path = "/api")
public interface XhsRebateUpdateSecondApprovalFeginService {
    @GetMapping("/base/xhs/rebateUpdateSecondApproval/approvalCallback")
    Result<String> approvalCallback(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);
}
