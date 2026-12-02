package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.FeiShuUserFeignService;
import com.semple.manager.out.vo.req.FeiShuGetUserInfo;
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
 * @className FeiShuUserHystrix
 * @date 2024/7/16
 * @description TODO
 */
@Component
public class FeiShuUserHystrix implements FeiShuUserFeignService {
    @Override
    public Result<FeiShuUserInfoRespVo> getUserInfo(FeiShuGetUserInfo req) {
        return Result.error();
    }
}
