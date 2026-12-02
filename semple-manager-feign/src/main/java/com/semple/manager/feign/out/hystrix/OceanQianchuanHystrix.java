package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.OceanQianchuanFeignService;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

/**
 * @ClassName OceanQianchuanHystrix
 * @Description 巨量千川fegin接口熔断方法
 * @Author aofaming
 * @Date 2024/3/21 11:12
 * @Version 1.0
 */
@Component
public class OceanQianchuanHystrix implements OceanQianchuanFeignService {

    @Override
    public Result batchRefreshToken() {
        return Result.error();
    }

    @Override
    public Result updateScheduleTime() {
        return Result.error();
    }

    @Override
    public Result generateAdLog() {
        return Result.error();
    }

    @Override
    public Result queryTransferResult() {
        return Result.error();
    }


    @Override
    public Result<GetAdvAcctInfoRespVo> getAccountInfo(String accessToken, Long advertiserId) {
        return Result.error();
    }
}
