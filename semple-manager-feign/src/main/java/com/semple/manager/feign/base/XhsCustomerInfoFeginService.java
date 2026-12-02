package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.GetCustByGroupIdRespVo;
import com.semple.manager.feign.base.hystrix.CustomerInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author zengzhewen
 * @date 2025/5/12 09:53
 * @description: 小红书客户信息feign
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsCustomerInfoFeignService", fallback = CustomerInfoHystrix.class,path = "/api")
public interface XhsCustomerInfoFeginService {


    /**
     * 通过群id 获取群绑定的客户
     * @param groupId
     * @param messagePlatformCode
     * @return
     */
    @GetMapping("/base/xhs/customerInfo/queryCustByGroupId")
    Result<GetCustByGroupIdRespVo> queryCustByGroupId(@RequestParam("groupId") String groupId, @RequestParam("messagePlatformCode") String messagePlatformCode);
}
