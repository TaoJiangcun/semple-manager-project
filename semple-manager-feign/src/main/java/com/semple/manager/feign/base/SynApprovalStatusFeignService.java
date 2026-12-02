package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.SynApprovalStatusHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @ClassName SynApprovalStatusFeignService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/29 17:13
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "synApprovalStatusFeignService",fallback = SynApprovalStatusHystrix.class,path = "/api")
public interface SynApprovalStatusFeignService {

    @GetMapping("/base/feiShuApproval/synFeishuApprovalStatus")
    Result synFeishuApprovalStatus();
}
