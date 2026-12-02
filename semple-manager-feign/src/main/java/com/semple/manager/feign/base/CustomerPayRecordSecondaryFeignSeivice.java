package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.CustomerPayRecordSecondaryFeignHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zengzhewen
 * @date 2026/5/6 11:55
 * @description:
 */
@FeignClient(value = "semple-manager-gateway", contextId = "customerPayRecordSecondaryFeignSeivice", fallback = CustomerPayRecordSecondaryFeignHystrix.class,path = "/api")
public interface CustomerPayRecordSecondaryFeignSeivice {

    /**
     * 审核状态变更回调
     * @param approvalCode
     * @param approvalStatus
     * @return
     */
    @GetMapping("/base/customer/payRecord/secondary/callback/updateApprovalStatus")
    Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);

}
