package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.FeiShuAuthFeignService;
import com.semple.manager.out.vo.req.FeiShuGetAppAccessToken;
import com.semple.manager.out.vo.req.FeiShuGetUserAccessToken;
import com.semple.manager.out.vo.resp.FeiShuUserInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.json.JSONObject;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * packageName com.semple.manager.feign.out.hystrix
 *
 * @author feilong
 * @version JDK 8
 * @className FeiShuAuthHystrix
 * @date 2024/7/16
 * @description TODO
 */
@Component
public class FeiShuAuthHystrix implements FeiShuAuthFeignService {
    @Override
    public Result<String> getAppAccessToken(FeiShuGetAppAccessToken req) {
        return Result.error();
    }

    @Override
    public Result<Map<String, String>> getUserAccessToken(FeiShuGetUserAccessToken req) {
        return Result.error();
    }

    @Override
    public Result<Map<String, String>> refreshAccessToken(FeiShuGetUserAccessToken req) {
        return Result.error();
    }

    @Override
    public Result<FeiShuUserInfoRespVo> userInfo(FeiShuGetUserAccessToken req) {
        return Result.error();
    }

    @Override
    public Result<String> batchRefreshAppAccessToken() {
        return Result.error();
    }

    @Override
    public Result<String> batchRefreshUserAccessToken() {
        return Result.error();
    }

    @Override
    public Result<String> batchRefreshTenantAccessToken() {
        return Result.error();
    }
}
