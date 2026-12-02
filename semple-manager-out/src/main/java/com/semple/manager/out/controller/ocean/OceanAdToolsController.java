package com.semple.manager.out.controller.ocean;

import com.semple.manager.common.service.ocean.ad.OceanToolsService;
import com.semple.manager.out.vo.resp.OceanAdRiskPromotionListRespVo;
import com.semple.manager.out.vo.resp.OceanAdScoreTotalRespVo;
import com.semple.manager.out.vo.resp.OceanAdToolsIndustryRespVo;
import com.semple.manager.out.vo.resp.OceanScoreViolationEventRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * packageName com.semple.manager.out.controller.ocean
 *
 * @author feilong
 * @version JDK 8
 * @className OceanToolsController
 * @date 2024/7/24
 * @description 巨量查询工具类
 */
@RestController
@RequestMapping("/ocean/tools")
public class OceanAdToolsController {

    @Autowired
    private OceanToolsService oceanToolsService;

    @GetMapping("/getIndustryList")
    public Result<Map<String, List<OceanAdToolsIndustryRespVo>>> getIndustryList(@RequestHeader("accessToken") String accessToken) {
        return Result.success(oceanToolsService.getIndustryList(accessToken));
    }

    @GetMapping("/getScoreTotalList")
    public Result<List<OceanAdScoreTotalRespVo>> getScoreTotalList(@RequestHeader("accessToken") String accessToken,
                                                                   @RequestParam("advertiserId") Long advertiserId,
                                                                   @RequestParam("businessLine") String businessLine,
                                                                   @RequestParam("year")  String year){
        return Result.success(oceanToolsService.getScoreTotalList(accessToken, advertiserId, businessLine,year));
    }
    @GetMapping("/getScoreViolationEvent")
    public Result<List<OceanScoreViolationEventRespVo>> getScoreViolationEvent(@RequestHeader("accessToken") String accessToken,
                                                                               @RequestParam("advertiserId") Long advertiserId,
                                                                               @RequestParam("businessLine") String businessLine,
                                                                               @RequestParam("startDate") String startDate,
                                                                               @RequestParam("endDate") String endDate){
        return Result.success(oceanToolsService.getScoreViolationEvent(accessToken, advertiserId, businessLine, startDate, endDate));
    }
    @GetMapping("/getRiskPromotionList")
    public Result<List<OceanAdRiskPromotionListRespVo>> getRiskPromotionList(@RequestParam("accessToken") String accessToken,
                                                                             @RequestParam("agentId") Long agentId,
                                                                             @RequestParam("materialIds") List<Long> materialIds,
                                                                             @RequestParam("businessLine") String businessLine,
                                                                             @RequestParam("startDate") String startDate,
                                                                             @RequestParam("endDate") String endDate){
        return Result.success(oceanToolsService.getRiskPromotionList(accessToken, agentId, materialIds, businessLine, startDate, endDate));
    }
}
