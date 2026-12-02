package com.semple.manager.feign.base;

import com.semple.manager.feign.base.hystrix.XhsBalanceDaySyncHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zengzhewen
 * @date 2026/1/6 16:31
 * @description: 小红书账号余额
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsBalanceDaySyncFeignService", fallback = XhsBalanceDaySyncHystrix.class, path = "/api")
public interface XhsBalanceDaySyncFeignService {

    /**
     * 发送请求获取账户余额数据
     * @return
     */
    @GetMapping("/base/xhs/balance/syncData")
    Result syncData();

    /**
     * 接口获取数据入库
     * @param data
     * @return
     */
    @PostMapping("/base/xhs/balance/receiveData")
    Result receiveData(@RequestBody byte[] data);


}
