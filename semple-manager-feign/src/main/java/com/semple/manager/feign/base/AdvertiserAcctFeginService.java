package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.feign.base.hystrix.AcctTypeRuleInfoFeginHystrix;
import com.semple.manager.feign.base.hystrix.AdvertiserAcctHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @ClassName AdvertiserAcctFeginService
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/22 18:00
 * @Version 1.0
 */
@FeignClient(value = "semple-manager-gateway", contextId = "advertiserAcctFeginService", fallback = AdvertiserAcctHystrix.class,path = "/api")
public interface AdvertiserAcctFeginService {




    /***
     * 通过广告账户id 获取广告账户信息
     * @author aofaming
     * @date 2024/8/22 18:04
       * @param advertiserId
       * @return Result<GetAdvertiserInfoRespVo>
     */
    @GetMapping("/base/adv/queryByAdvId")
    Result<Map<String,GetAdvertiserInfoRespVo>> queryByAdvId(@RequestParam("advertiserIds") List<Long> advertiserIds,@RequestParam("corporateId") Long corporateId,@RequestParam("tranType") int tranType);

    @GetMapping("/base/adv/syncOceanAdvertiserStatus")
    Result<String> syncOceanAdvertiserStatus();
    @GetMapping("/base/adv/findExistingAccountIds")
    Result<List<String>> findExistingAccountIds(@RequestParam("advertiserIds") List<String> advertiserIds, @RequestParam("corporateId") Long corporateId);
}
