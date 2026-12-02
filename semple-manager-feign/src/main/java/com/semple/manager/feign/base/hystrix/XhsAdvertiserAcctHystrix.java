package com.semple.manager.feign.base.hystrix;

import com.semple.manager.base.vo.resp.xhs.GetXhsAdvertiserInfoRespVo;
import com.semple.manager.feign.base.XhsAdvertiserAcctFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author zengzhewen
 * @date 2025/5/12 09:53
 * @description: 小红书广告账户feign 熔断器
 */
@Component
public class XhsAdvertiserAcctHystrix implements XhsAdvertiserAcctFeginService {

    @Override
    public Result<Map<String, GetXhsAdvertiserInfoRespVo>> queryByCampaignAccountId(List<String> campaignAccountIds) {
        return Result.error();
    }

    @Override
    public Result<Map<String, GetXhsAdvertiserInfoRespVo>> queryBySubAdvertiserId(List<String> subAdvertiserIds) {
        return Result.error();
    }
}
