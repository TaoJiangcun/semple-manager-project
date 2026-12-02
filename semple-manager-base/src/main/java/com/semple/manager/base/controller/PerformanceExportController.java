package com.semple.manager.base.controller;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.PerformanceExportServiceImpl;
import com.semple.manager.base.vo.req.PerformanceExportReqVo;
import com.semple.manager.base.vo.resp.ocean.ExportPerformanceAcctCostRankRespVo;
import com.semple.manager.base.vo.resp.ocean.ExportPerformanceFirstSubjectRespVo;
import com.semple.manager.base.vo.resp.ocean.ExportPerformanceNewAcctRespVo;
import com.semple.manager.base.vo.resp.ocean.ExportPerformanceNewSubjectRespVo;
import com.semple.manager.utils.util.Result;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zengzhewen
 * @date 2026/1/28 10:34
 * @description: 业绩报表导出
 */
@RestController
@RequestMapping("/performance/")
public class PerformanceExportController {

    @Autowired
    private PerformanceExportServiceImpl performanceExportService;


    /**
     * 导出业绩报表统计
     * @param reqVo
     * @return
     */
    @GetMapping("/export")
    @PreAuthorize(prems = "performance:export")
    public Result<Boolean> exportPerformanceRank(PerformanceExportReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        if (StringUtils.isBlank(reqVo.getPeriodType()) || reqVo.getQueryType() == null) {
            return Result.error("参数为空");
        }
        reqVo.setCorporateId(corporateId);
        if (reqVo.getQueryType() == 1) {
            return Result.success(performanceExportService.executeExport(reqVo, ExportTypeEnum.PERFORMANCE_ACCT_COST_RANK_LIST, userId, ExportPerformanceAcctCostRankRespVo.class, ExportSourceTypeEnum.OCEAN));
        } else if (reqVo.getQueryType() == 2) {
            return Result.success(performanceExportService.executeExport(reqVo, ExportTypeEnum.PERFORMANCE_FIRST_SUBJECT_RANK_LIST, userId, ExportPerformanceFirstSubjectRespVo.class, ExportSourceTypeEnum.OCEAN));
        } else if (reqVo.getQueryType() == 3) {
            return Result.success(performanceExportService.executeExport(reqVo, ExportTypeEnum.PERFORMANCE_NEW_SUBJECT_RANK_LIST, userId, ExportPerformanceNewSubjectRespVo.class, ExportSourceTypeEnum.OCEAN));
        } else if (reqVo.getQueryType() == 4) {
            return Result.success(performanceExportService.executeExport(reqVo, ExportTypeEnum.PERFORMANCE_NEW_ACCT_RANK_LIST, userId, ExportPerformanceNewAcctRespVo.class, ExportSourceTypeEnum.OCEAN));
        } else {
            return Result.error();
        }
    }
}
