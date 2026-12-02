package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.OceanAdFeignService;
import com.semple.manager.out.vo.resp.GetAdvAcctInfoRespVo;
import com.semple.manager.out.vo.resp.QueryAdvAcctInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @ClassName OceanAdServiceHystrix
 * @Description 巨量广告fegin接口熔断方法
 * @Author aofaming
 * @Date 2024/3/21 11:05
 * @Version 1.0
 */
@Component
public class OceanAdHystrix implements OceanAdFeignService {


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

    @Override
    public Result<List<QueryAdvAcctInfoRespVo>> queryAccountInfo(String accessToken, List<Long> accountIds) {
        return Result.error();
    }
}
