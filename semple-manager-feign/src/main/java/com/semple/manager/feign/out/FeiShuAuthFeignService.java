package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.FeiShuAuthHystrix;
import com.semple.manager.out.vo.req.FeiShuGetAppAccessToken;
import com.semple.manager.out.vo.req.FeiShuGetUserAccessToken;
import com.semple.manager.out.vo.resp.FeiShuUserInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.json.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * packageName com.semple.manager.feign.out
 *
 * @author feilong
 * @version JDK 8
 * @interface FeiShuAuthFeignService
 * @date 2024/7/16
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", contextId = "feiShuAuthFeignService", fallback = FeiShuAuthHystrix.class,path = "/api")
public interface FeiShuAuthFeignService {
    @PostMapping("/out/feishu/auth/appAccessToken")
    Result<String> getAppAccessToken(@RequestBody FeiShuGetAppAccessToken req);

    @PostMapping("/out/feishu/auth/userAccessToken")
    Result<Map<String, String>> getUserAccessToken(@RequestBody FeiShuGetUserAccessToken req);

    @PostMapping("/out/feishu/auth/refreshAccessToken")
    Result<Map<String, String>> refreshAccessToken(@RequestBody FeiShuGetUserAccessToken req);

    @PostMapping("/out/feishu/auth/userInfo")
    Result<FeiShuUserInfoRespVo> userInfo(@RequestBody FeiShuGetUserAccessToken req);

    @GetMapping("/out/feishu/auth/batchRefreshAppAccessToken")
    Result<String> batchRefreshAppAccessToken();

    @GetMapping("/out/feishu/auth/batchRefreshUserAccessToken")
    Result<String> batchRefreshUserAccessToken();

    @GetMapping("/out/feishu/auth/batchRefreshTenantAccessToken")
    Result<String> batchRefreshTenantAccessToken();


}
