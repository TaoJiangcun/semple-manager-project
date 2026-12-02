package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import com.semple.manager.feign.base.hystrix.XhsRebateSecondInfoFeginServiceHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * packageName com.semple.manager.feign.base
 *
 * @author feilong
 * @version JDK 8
 * @interface RebateInfoFeginService
 * @date 2024/8/21
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsRebateSecondInfoFeginService",fallback = XhsRebateSecondInfoFeginServiceHystrix.class,path = "/api")
public interface XhsRebateSecondInfoFeginService {
    @PostMapping("/base/xhs/rebateSecondInfo/updateEffectiveStatusById")
    Result<String> updateEffectiveStatusById(@RequestParam("id") Long id);

    @GetMapping("/base/xhs/rebateSecondInfo/find/queryBySubAdvertiserIds")
    Result<List<QueryXhsRebateInfoRespVo>> queryBySubAdvertiserIds(@RequestParam("agentId")Long agentId, @RequestParam("advertiserAcctInfoIds") String advertiserAcctInfoIds);
}
