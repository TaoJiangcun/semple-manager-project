package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.TxRebateInsertApprovalFeginHystrix;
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
@FeignClient(value = "semple-manager-gateway", contextId = "txRebateInsertApprovalFeginService",fallback = TxRebateInsertApprovalFeginHystrix.class,path = "/api")
public interface TxRebateInsertApprovalFeginService {
    @GetMapping("/base/tx/rebateInsertApproval/updateRebateApproval")
    Result<String> updateInsertRebateApproval(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus);
}
