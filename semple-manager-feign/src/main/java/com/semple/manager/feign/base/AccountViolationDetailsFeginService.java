package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.AccountViolationDetailsHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @author feilong
 * @date 2025年06月19日 17:29
 * @description
 */
@FeignClient(value = "semple-manager-gateway", contextId = "accountViolationDetailsFeginService", fallback = AccountViolationDetailsHystrix.class,path = "/api")
public interface AccountViolationDetailsFeginService {
    @GetMapping("/base/accountViolationDetails/checkUnAppealViolation")
    Result<Boolean> checkUnAppealViolation();

    @GetMapping("/base/accountViolationDetails/syncAccountViolationDetails")
    Result<Boolean> syncAccountViolationDetails();
}
