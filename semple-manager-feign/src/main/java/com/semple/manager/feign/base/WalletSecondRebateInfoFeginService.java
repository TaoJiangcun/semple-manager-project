package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.WalletSecondRebateInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zengzhewen
 * @date 2025/12/15 15:52
 * @description:
 */
@FeignClient(value = "semple-manager-gateway", contextId = "walletSecondRebateInfoFeginService", fallback = WalletSecondRebateInfoHystrix.class,path = "/api")
public interface WalletSecondRebateInfoFeginService {

    @GetMapping("/base/walletSecond/rebate/updateEffectiveStatusById")
    Result<String> updateEffectiveStatusById(@RequestParam("id") Long id);
}
