package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.GetCustByGroupIdRespVo;
import com.semple.manager.feign.base.hystrix.CustomerGroupInfoHystrix;
import com.semple.manager.feign.base.hystrix.CustomerInfoHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @ClassName CustomerInfoFeginService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/22 16:28
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "customerInfoFeignService", fallback = CustomerInfoHystrix.class,path = "/api")
public interface CustomerInfoFeginService {




    /***
     * 通过群id 获取群绑定的客户
     * @author aofaming
     * @date 2024/8/22 16:34
       * @param groupId 
 * @param messagePlatformCode 
       * @return Result<GetCustByGroupIdRespVo> 
     */
    @GetMapping("/base/customerInfo/queryCustByGroupId")
    Result<GetCustByGroupIdRespVo> queryCustByGroupId(@RequestParam("groupId") String groupId, @RequestParam("messagePlatformCode") String messagePlatformCode);

    /**
     * 查询客服是否配置小红书支付
     * @param custId
     * @return
     */
    @GetMapping("/base/customerInfo/queryXhsPayUserSettingByCustId")
    Result<Boolean> queryXhsPayUserSettingByCustId(@RequestParam("custId") String custId);
}
