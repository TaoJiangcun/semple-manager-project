package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.feign.base.hystrix.AdvertiserAcctHystrix;
import com.semple.manager.feign.base.hystrix.TxAdvertiserAcctHystrix;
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
@FeignClient(value = "semple-manager-gateway", contextId = "txAdvertiserAcctFeginService", fallback = TxAdvertiserAcctHystrix.class,path = "/api")
public interface TxAdvertiserAcctFeginService {




    /***
     * 通过广告账户id 获取广告账户信息
     * @author aofaming
     * @date 2024/8/22 18:04
       * @param advertiserId
       * @return Result<GetAdvertiserInfoRespVo>
     */
    @GetMapping("/base/tx/adv/queryByAdvId")
    Result<Map<String,GetAdvertiserInfoRespVo>> queryByAdvId(@RequestParam("advertiserIds") List<Long> advertiserIds,
                                                             @RequestParam("tranType") int tranType,@RequestParam("corporateId") Long corporateId);
    @GetMapping("/base/tx/adv/findExistingAccountIds")
    Result<List<String>> findExistingAccountIds(@RequestParam("advertiserIds") List<String> advertiserIds, @RequestParam("corporateId") Long corporateId);
}
