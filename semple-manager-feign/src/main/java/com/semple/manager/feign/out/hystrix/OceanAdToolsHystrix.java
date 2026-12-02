package com.semple.manager.feign.out.hystrix;

import com.semple.manager.feign.out.OceanAdToolsFeigenService;
import com.semple.manager.out.vo.resp.OceanAdRiskPromotionListRespVo;
import com.semple.manager.out.vo.resp.OceanAdScoreTotalRespVo;
import com.semple.manager.out.vo.resp.OceanAdToolsIndustryRespVo;
import com.semple.manager.out.vo.resp.OceanScoreViolationEventRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.feign.out
 *
 * @author feilong
 * @version JDK 8
 * @className OceanAdToolsHystrix
 * @date 2024/7/24
 * @description 巨量广告工具
 */

public class OceanAdToolsHystrix implements OceanAdToolsFeigenService {
    @Override
    public Result<Map<String, List<OceanAdToolsIndustryRespVo>>> getIndustryList(String accessToken) {
        return Result.error();
    }

    @Override
    public Result<List<OceanAdScoreTotalRespVo>> getScoreTotalList(String accessToken, Long advertiserId, String businessLine,String year) {
        return Result.error();
    }

    @Override
    public Result<List<OceanScoreViolationEventRespVo>> getScoreViolationEvent(String accessToken, Long advertiserId, String businessLine,String startDate, String endDate) {
        return Result.error();
    }

    @Override
    public Result<List<OceanAdRiskPromotionListRespVo>> getRiskPromotionList(String accessToken, Long agentId, List<Long> materialIds, String businessLine, String startDate, String endDate) {
        return Result.error();
    }
}
