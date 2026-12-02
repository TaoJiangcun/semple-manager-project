package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.feign.base.hystrix.OneStopAuthHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @ClassName OneStopAuthInfoFeignService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/14 16:07
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "oneStopAuthInfoFeignService", fallback = OneStopAuthHystrix.class, path = "/api")
public interface OneStopAuthInfoFeignService {


    @PutMapping("/base/oneStopAuth/update/authStatusCode")
    Result<String> updateAuthStatusCode(@RequestParam("agentId") Long agentId,
                                        @RequestParam("authUser") String authUser,
                                        @RequestParam("authTypeCode") String authTypeCode,
                                        @RequestParam("authStatusCode") String authStatusCode);


    /**
     * oneStopAuth
     *
     * @param agentId
     * @param authTypeCode
     * @return Result<List < OneStopAuthInfoRespVo>>
     * @author aofaming
     * @date 2024/8/23 11:17
     */
    @GetMapping("/base/oneStopAuth/find/agentIdAndAuthTypeCode")
    Result<List<OneStopAuthInfoRespVo>> findAgentIdAndAuthTypeCode(
            @RequestParam("agentId") Long agentId,
            @RequestParam("authTypeCode") String authTypeCode
    );

    /**
     * 根据appId查询小红书secret
     * @param appId
     * @return
     */
    @GetMapping("/base/oneStopAuth/querySecretByAppId")
    Result<String> querySecretByAppId(@RequestParam("appId") String appId);

    /**
     * 更新一站式授权状态码
     * @param appId
     * @param authStatusCode
     * @return
     */
    @GetMapping("/base/oneStopAuth/changeAuthStatusCode")
    Result<Boolean> changeAuthStatusCode(@RequestParam("appId") String appId, @RequestParam("authStatusCode") String authStatusCode, @RequestParam(value = "acctId", required = false) String acctId, @RequestParam(value = "virtualSellerId", required = false) String virtualSellerId);
}
