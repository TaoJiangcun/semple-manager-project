package com.semple.manager.feign.out;

import com.semple.manager.base.vo.req.xhs.XhsBalanceDayFeignReqVo;
import com.semple.manager.feign.out.hystrix.XhsBalanceDayHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/1/6 15:09
 * @description:
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsBalanceDayFeignService", fallback = XhsBalanceDayHystrix.class, path = "/api")
public interface XhsBalanceDayFeignService {

    @PostMapping("/out/xhs/balanceDay/syncData")
    Result syncData(@RequestBody List<XhsBalanceDayFeignReqVo> paramList);
}
