package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.AfterPointApplicationHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zengzhewen
 * @date 2025/8/6 10:12
 * @description: 后返申请
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "afterPointApplicationFeignService", fallback = AfterPointApplicationHystrix.class, path = "/api")
public interface AfterPointApplicationFeignService {

    /**
     * 审核状态变更回调
     * @param approvalCode
     * @param approvalStatus
     * @return
     */
    @GetMapping("/base/afterPoint/callback/updateApprovalStatus")
    Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);

}
