package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.FeiShuUserHystrix;
import com.semple.manager.out.vo.req.FeiShuGetUserInfo;
import com.semple.manager.out.vo.resp.FeiShuUserInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.json.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * packageName com.semple.manager.feign.out
 *
 * @author feilong
 * @version JDK 8
 * @interface FeiShuUserService
 * @date 2024/7/16
 * @description TODO
 */
@FeignClient(value = "semple-manager-gateway", contextId = "feiShuUserFeignService", fallback = FeiShuUserHystrix.class,path = "/api")
public interface FeiShuUserFeignService {
    @PostMapping("/out/feishu/user/info")
    public Result<FeiShuUserInfoRespVo> getUserInfo(@RequestBody FeiShuGetUserInfo req);
}
