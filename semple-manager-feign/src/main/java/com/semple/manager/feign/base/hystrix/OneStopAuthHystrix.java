package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.OneStopAuthInfoRespVo;
import com.semple.manager.feign.base.OneStopAuthInfoFeignService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @ClassName OneStopAuthHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/14 16:08
 * @Version 1.0
 */
@Component
public class OneStopAuthHystrix implements OneStopAuthInfoFeignService {

    @Override
    public Result<String> updateAuthStatusCode(Long agentId, String authUser, String authTypeCode, String authStatusCode) {
        return Result.error();
    }

    @Override
    public Result<List<OneStopAuthInfoRespVo>> findAgentIdAndAuthTypeCode(Long agentId, String authTypeCode) {
        return Result.error();
    }

    @Override
    public Result<String> querySecretByAppId(String appId) {
        return Result.error();
    }

    @Override
    public Result<Boolean> changeAuthStatusCode(String appId, String authStatusCode, String acctId, String virtualSellerId) {
        return Result.error();
    }
}
