package com.semple.manager.feign.base;

import com.semple.manager.base.vo.resp.xhs.GetXhsAdvertiserInfoRespVo;
import com.semple.manager.feign.base.hystrix.AdvertiserAcctHystrix;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/5/12 09:53
 * @description: 小红书广告账户feign
 */
@FeignClient(value = "semple-manager-gateway", configuration = com.semple.manager.feign.config.FeignConfig.class, contextId = "xhsAdvertiserAcctFeginService", fallback = AdvertiserAcctHystrix.class,path = "/api")
public interface XhsAdvertiserAcctFeginService {

    /**
     * 通过广告账户投放账户id 获取广告账户信息
     * @param campaignAccountIds
     * @return
     */
    @PostMapping("/base/xhs/advertiserAcctInfo/queryByCampaignAccountId")
    Result<Map<String, GetXhsAdvertiserInfoRespVo>> queryByCampaignAccountId(@RequestBody List<String> campaignAccountIds);



    /**
     * 通过广告账户投放账户id 获取广告账户信息
     * @param campaignAccountIds
     * @return
     */
    @PostMapping("/base/xhs/advertiserAcctInfo/queryBySubAdvertiserId")
    Result<Map<String, GetXhsAdvertiserInfoRespVo>> queryBySubAdvertiserId(@RequestBody List<String> subAdvertiserIds);
}
