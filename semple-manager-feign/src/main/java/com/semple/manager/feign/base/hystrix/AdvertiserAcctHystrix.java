package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.feign.base.AdvertiserAcctFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @ClassName AdvertiserAcctHystrix
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/22 18:01
 * @Version 1.0
 */
@Component
public class AdvertiserAcctHystrix implements AdvertiserAcctFeginService {

    @Override
    public Result<Map<String,GetAdvertiserInfoRespVo>> queryByAdvId(List<Long> advertiserId, Long corporateId,int tranType) {
        return Result.error();
    }

    @Override
    public Result<String> syncOceanAdvertiserStatus() {
        return Result.error();
    }
    @Override
    public Result<List<String>> findExistingAccountIds(List<String> advertiserIds, Long corporateId) {
        return Result.error();
    }
}
