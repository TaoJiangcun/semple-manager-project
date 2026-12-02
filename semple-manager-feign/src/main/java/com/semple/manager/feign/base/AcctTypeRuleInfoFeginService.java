package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.AcctTypeRuleInfoFeginHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @className AcctTypeRuleInfoFeginService
 * @date 2024/8/21
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", contextId = "acctTypeRuleInfoFeginService", fallback = AcctTypeRuleInfoFeginHystrix.class,path = "/api")
public interface AcctTypeRuleInfoFeginService {

    @PostMapping("/base/acctTypeRule/updateEffectiveStatusById")
    Result<String> updateEffectiveStatusById(@RequestParam("id") Long id);
}
