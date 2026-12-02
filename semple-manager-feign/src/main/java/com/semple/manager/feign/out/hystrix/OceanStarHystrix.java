package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.OceanAdFeignService;
import com.semple.manager.feign.out.OceanStarFeignService;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName OceanAdServiceHystrix
 * @Description 巨量广告fegin接口熔断方法
 * @Author aofaming
 * @Date 2024/3/21 11:05
 * @Version 1.0
 */
@Component
public class OceanStarHystrix implements OceanStarFeignService {


    @Override
    public Result<GetAdvAcctInfoRespVo> getAccountInfo(String accessToken, Long starId) {
        return Result.error();
    }
}
