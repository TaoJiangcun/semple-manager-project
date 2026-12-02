package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.CustFollowUpRecordFeignHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @author zengzhewen
 * @date 2026/1/19 17:00
 * @description:
 */
@FeignClient(value = "semple-manager-gateway", contextId = "custFollowUpRecordFeignService", fallback = CustFollowUpRecordFeignHystrix.class,path = "/api")
public interface CustFollowUpRecordFeignService {

    /**
     * 刷新数据
     * @return
     */
    @GetMapping("/base/followup/refreshTime")
    Result refreshTime();

    /**
     * 离职后检查状态，加入公海池
     * @return
     */
    @GetMapping("/base/followup/refreshPublic")
    Result<Boolean> refreshPublic();
}
