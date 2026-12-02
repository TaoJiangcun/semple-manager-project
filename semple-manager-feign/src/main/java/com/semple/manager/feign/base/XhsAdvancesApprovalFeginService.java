package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.AdvancesDelayApprovalHystrix;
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
@FeignClient( value = "semple-manager-gateway", contextId = "xhsAdvancesApprovalFeginService",fallback = AdvancesDelayApprovalHystrix.class,path = "/api")
public interface XhsAdvancesApprovalFeginService {


    @GetMapping("/base/xhs/advancesApproval/updateAdvancesUsedAmount")
    Result<Boolean> updateAdvancesUsedAmount(@RequestParam("reserveAcctId") String reserveAcctId, @RequestParam("amount") BigDecimal amount, @RequestParam(value = "updateBy",required = false) String updateBy);
}
