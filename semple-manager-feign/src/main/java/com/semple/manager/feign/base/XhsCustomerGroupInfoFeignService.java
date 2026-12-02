package com.semple.manager.feign.base;

import com.semple.manager.base.vo.req.AddCustomerGroupInfoReqVo;
import com.semple.manager.feign.base.hystrix.CustomerGroupInfoHystrix;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


/**
 * @ClassName CustomerGroupInfoFeignService
 * @Description 客户群
 * @Author aofaming
 * @Date 2024/8/15 10:07
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsCustomerGroupInfoFeignService", fallback = CustomerGroupInfoHystrix.class,path = "/api")
public interface XhsCustomerGroupInfoFeignService {


    @PostMapping("/base/xhs/customerGroupInfo/insert")
    Result<String> insert(@Valid @RequestBody AddCustomerGroupInfoReqVo addCustomerGroupInfoReqVo);
}
