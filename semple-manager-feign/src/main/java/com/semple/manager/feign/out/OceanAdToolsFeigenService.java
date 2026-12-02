package com.semple.manager.feign.out;

import com.semple.manager.feign.out.hystrix.OceanAdToolsHystrix;
import com.semple.manager.out.vo.resp.OceanAdRiskPromotionListRespVo;
import com.semple.manager.out.vo.resp.OceanAdScoreTotalRespVo;
import com.semple.manager.out.vo.resp.OceanAdToolsIndustryRespVo;
import com.semple.manager.out.vo.resp.OceanScoreViolationEventRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.feign.out
 *
 * @author feilong
 * @version JDK 8
 * @className OceanAdToolsFeigenService
 * @date 2024/7/24
 * @description 巨量广告工具
 */
@FeignClient(value = "semple-manager-gateway", contextId = "oceanAdToolsFeigenService", fallback = OceanAdToolsHystrix.class, path = "/api")
public interface OceanAdToolsFeigenService {

    @GetMapping("/out/ocean/tools/getIndustryList")
    Result<Map<String, List<OceanAdToolsIndustryRespVo>>> getIndustryList(@RequestHeader("accessToken") String accessToken);

    @GetMapping("/out/ocean/tools/getScoreTotalList")
    Result<List<OceanAdScoreTotalRespVo>> getScoreTotalList(@RequestHeader("accessToken") String accessToken,
                                                            @RequestParam("advertiserId") Long advertiserId,
                                                            @RequestParam("businessLine") String businessLine,
                                                            @RequestParam("year") String year);

    @GetMapping("/out/ocean/tools/getScoreViolationEvent")
    Result<List<OceanScoreViolationEventRespVo>> getScoreViolationEvent(@RequestHeader("accessToken") String accessToken,
                                                                        @RequestParam("advertiserId") Long advertiserId,
                                                                        @RequestParam("businessLine") String businessLine,
                                                                        @RequestParam(value = "startDate", required = false) String startDate,
                                                                        @RequestParam(value = "endDate", required = false) String endDate
    );

    @GetMapping("/out/ocean/tools/getRiskPromotionList")
    Result<List<OceanAdRiskPromotionListRespVo>> getRiskPromotionList(@RequestParam("accessToken") String accessToken,
                                                                      @RequestParam("agentId") Long agentId,
                                                                      @RequestParam("materialIds") List<Long> materialIds,
                                                                      @RequestParam("businessLine") String businessLine,
                                                                      @RequestParam("startDate") String startDate,
                                                                      @RequestParam("endDate") String endDate);
}
