package com.semple.manager.report.controller;

import com.semple.manager.base.vo.req.DataOverviewReqVo;
import com.semple.manager.base.vo.req.PayRecordStatisticsReqVo;
import com.semple.manager.base.vo.resp.DataOverviewRespVo;
import com.semple.manager.base.vo.resp.SubjectCostRankRespVo;
import com.semple.manager.report.annotation.PreAuthorize;
import com.semple.manager.report.service.DataOverviewService;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/9/24 9:49
 * @description: 数据概览
 */
@RestController
@RequestMapping("/home")
public class DataOverviewController {

    @Autowired
    private DataOverviewService dataOverviewService;

    /**
     * 数据概览
     * @param param
     * @return
     */
    @PreAuthorize(prems = "home:dataOverview")
    @PostMapping("/dataOverview")
    public Result<List<DataOverviewRespVo>> dataOverview(@RequestBody DataOverviewReqVo param, @RequestHeader("corporateId") Long corporateId) {
        param.setCorporateId(corporateId);
        return Result.success(dataOverviewService.dataOverview(param));
    }

    /**
     * 打款统计
     * @param param
     * @return
     */
    @PreAuthorize(prems = "home:dataOverview")
    @GetMapping("/payRecordStatistics")
    public Result<List<DataOverviewRespVo>> payRecordStatistics(PayRecordStatisticsReqVo param, @RequestHeader("corporateId") Long corporateId) {
        param.setCorporateId(corporateId);
        return Result.success(dataOverviewService.payRecordStatistics(param));
    }

    /**
     * 主体消耗top20
     * @param param
     * @return
     */
    @PreAuthorize(prems = "home:dataOverview")
    @PostMapping("/subjectCostRank")
    public Result<List<SubjectCostRankRespVo>> subjectCostRank(@RequestBody DataOverviewReqVo param, @RequestHeader("corporateId") Long corporateId) {
        param.setCorporateId(corporateId);
        return Result.success(dataOverviewService.subjectCostRank(param,1));
    }

    /**
     * 账户消耗top20
     * @param param
     * @return
     */
    @PreAuthorize(prems = "home:dataOverview")
    @PostMapping("/advertierCostRank")
    public Result<List<SubjectCostRankRespVo>> advertierCostRank(@RequestBody DataOverviewReqVo param, @RequestHeader("corporateId") Long corporateId) {
        param.setCorporateId(corporateId);
        return Result.success(dataOverviewService.subjectCostRank(param, 2));
    }
}
