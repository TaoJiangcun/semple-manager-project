package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.RebateSecondInfoFeginServiceHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateInfoFeginService
 * @date 2024/8/21
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", contextId = "rebateSecondInfoFeginService",fallback = RebateSecondInfoFeginServiceHystrix.class,path = "/api")
public interface RebateSecondInfoFeginService {
    @PostMapping("/base/rebateInfo/second/updateEffectiveStatusById")
    Result<String> updateEffectiveStatusById(@RequestParam("id") Long id);
}
