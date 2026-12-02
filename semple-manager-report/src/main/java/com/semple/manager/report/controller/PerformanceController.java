package com.semple.manager.report.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.report.annotation.PreAuthorize;
import com.semple.manager.report.service.PerformanceService;
import com.semple.manager.report.vo.resp.AcctCostRespVo;
import com.semple.manager.report.vo.resp.DataOverviewRespVo;
import com.semple.manager.report.vo.resp.FirstRechargeSubjectRespVo;
import com.semple.manager.report.vo.resp.GetUserRespVo;
import com.semple.manager.report.vo.resp.NewAcctRespVo;
import com.semple.manager.report.vo.resp.NewSubjectRespVo;
import com.semple.manager.report.vo.resp.PerformDataOverviewRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/***
 * 业绩报表
 * @author ：aofaming
 * @date ：2025/10/22 14:05
 */
@RestController
@RequestMapping("/performance/")
public class PerformanceController {



    @Autowired
    private PerformanceService performanceService;

    /**
     * 业绩数据概览
     *
     * @param platformId 平台id
     * @param userId     用户id
     * @param periodType 时间类型
     * @return
     */
    @GetMapping("dataOverview")
    @PreAuthorize(prems = "performance:report")
    public Result<List<DataOverviewRespVo>> dataOverview(@RequestParam(value = "platformId", required = false) String platformId,
                                                         @RequestParam(value = "userId", required = false) String userId,
                                                         @RequestParam(value = "periodType") String periodType,
                                                         @RequestHeader("corporateId") Long corporateId) {
        return Result.success(performanceService.dataOverview(platformId, userId, periodType, corporateId));
    }


    /**
     * 账户消耗排行榜
     *
     * @param platformId 平台id
     * @param userId     用户id
     * @param periodType 时间类型
     * @return
     */
    @GetMapping("acctCostRank")
    @PreAuthorize(prems = "performance:report")
    public Result<Page<AcctCostRespVo>> acctCostRank(@RequestParam(value = "platformId", required = false) String platformId,
                                                     @RequestParam(value = "acctType", required = false) String acctType,
                                                     @NotEmpty(message = "时间周期不可为空") @RequestParam(value = "periodType") String periodType,
                                                     @NotNull(message = "第几页不能为空") @RequestParam(value = "pageNum") Integer pageNum,
                                                     @NotNull(message = "每页条数不能为空")@RequestParam(value = "pageSize") Integer pageSize,
                                                     @RequestHeader("corporateId") Long corporateId) {
        return Result.success(performanceService.acctCostRank(platformId, acctType, periodType, pageNum, pageSize, corporateId));
    }


    /**
     * 首充客户排行榜
     *
     * @param platformId 平台id
     * @param userId     用户id
     * @param periodType 时间类型
     * @return
     */
    @GetMapping("firstRechargeSubjectRank")
    @PreAuthorize(prems = "performance:report")
    public Result<Page<FirstRechargeSubjectRespVo>> firstRechargeSubjectRank(@RequestParam(value = "platformId", required = false) String platformId,
                                                                       @RequestParam(value = "acctType", required = false) String acctType,
                                                                             @NotEmpty(message = "时间周期不可为空") @RequestParam(value = "periodType") String periodType,
                                                                             @NotNull(message = "第几页不能为空") @RequestParam(value = "pageNum") Integer pageNum,
                                                                             @NotNull(message = "每页条数不能为空")@RequestParam(value = "pageSize") Integer pageSize,
                                                                       @RequestHeader("corporateId") Long corporateId) {
        return Result.success(performanceService.firstRechargeSubjectRank(platformId, acctType, periodType, pageNum, pageSize, corporateId));
    }


    /**
     * 新开主体排行榜
     *
     * @param platformId 平台id
     * @param userId     用户id
     * @param periodType 时间类型
     * @return
     */
    @GetMapping("newSubjectRank")
    @PreAuthorize(prems = "performance:report")
    public Result<Page<NewSubjectRespVo>> newSubjectRank(@RequestParam(value = "platformId", required = false) String platformId,
                                                         @NotEmpty(message = "时间周期不可为空") @RequestParam(value = "periodType") String periodType,
                                                         @NotNull(message = "第几页不能为空") @RequestParam(value = "pageNum") Integer pageNum,
                                                         @NotNull(message = "每页条数不能为空")@RequestParam(value = "pageSize") Integer pageSize,
                                                   @RequestHeader("corporateId") Long corporateId) {
        return Result.success(performanceService.newSubjectRank(platformId, periodType, pageNum, pageSize, corporateId));
    }


    /**
     * 新开账户排行榜
     *
     * @param platformId 平台id
     * @param userId     用户id
     * @param periodType 时间类型
     * @return
     */
    @GetMapping("newAcctRank")
    @PreAuthorize(prems = "performance:report")
    public Result<Page<NewAcctRespVo>> newAcctRank(@RequestParam(value = "platformId", required = false) String platformId,
                                             @RequestParam(value = "acctType", required = false) String acctType,
                                                   @NotEmpty(message = "时间周期不可为空") @RequestParam(value = "periodType") String periodType,
                                                   @NotNull(message = "第几页不能为空") @RequestParam(value = "pageNum") Integer pageNum,
                                                   @NotNull(message = "每页条数不能为空")@RequestParam(value = "pageSize") Integer pageSize,
                                             @RequestHeader("corporateId") Long corporateId) {
        return Result.success(performanceService.newAcctRank(platformId, acctType, periodType, pageNum, pageSize, corporateId));
    }




    @GetMapping("count")
    public Result<String> count(@RequestHeader("corporateId") Long corporateId) {
        return Result.success(performanceService.count(corporateId));
    }


    @GetMapping("synCount")
    public Result<String> synCount(@RequestParam("corporateId") Long corporateId) {
        return Result.success(performanceService.count(corporateId));
    }


    @GetMapping("getSynTime")
    @PreAuthorize(prems = "performance:report")
    public Result<String> getSynTime(@RequestHeader("corporateId") Long corporateId) {
        return Result.success(performanceService.getSynTime(corporateId));
    }
}
