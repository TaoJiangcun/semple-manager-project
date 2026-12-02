package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.ContractApprovalHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "semple-manager-gateway", contextId = "contractApprovalFeginService", fallback = ContractApprovalHystrix.class,path = "/api")
public interface ContractApprovalFeginService {
    @GetMapping("/base/contractApproval/taskCheck")
    Result<String> taskCheck();

    @GetMapping("/base/contractApproval/syncContractApprovalInfo")
    Result<String> syncContractApprovalInfo(@RequestParam("corporateId") Long corporateId, @RequestParam("instanceCode") String instanceCode, @RequestParam("approvalCode") String approvalCode);
}

