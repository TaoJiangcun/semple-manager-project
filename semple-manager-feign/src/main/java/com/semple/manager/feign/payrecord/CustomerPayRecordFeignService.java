package com.semple.manager.feign.payrecord;

import com.semple.manager.feign.payrecord.hystrix.CustomerPayRecordHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @author zengzhewen
 * @date 2025/4/10 14:08
 * @description: 对公打款feign
 */
@FeignClient(value = "semple-manager-gateway", contextId = "customerPayRecordFeignService", fallback = CustomerPayRecordHystrix.class, path = "/api")
public interface CustomerPayRecordFeignService {

    /**
     * 批量新增对公打款
     * @return
     */
    @PostMapping("/payrecord/customer/payRecord/syncPayRecordByXYT")
    Result<Boolean> syncPayRecordByXYT();
}
