package com.semple.manager.base.controller.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.xhs.vo.ExportXhsConsumeReportRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.xhs.XhsConsumeReportExportServiceImpl;
import com.semple.manager.base.service.xhs.XhsConsumeReportService;
import com.semple.manager.base.vo.req.xhs.XhsConsumeReportReqVo;
import com.semple.manager.base.vo.req.xhs.XhsConsumeReportUpdateReqVo;
import com.semple.manager.base.vo.resp.XhsConsumeReportStatisticsRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsConsumeReportSyncStatusRespVo;
import com.semple.manager.feign.report.XhsConsumeReportFeginService;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @author feilong
 * @date 2025年09月05日 15:43
 * @description
 */
@RestController
@RequestMapping("/xhs/consumeReport")
public class XhsConsumeReportController {
    @Autowired
    private XhsConsumeReportService xhsConsumeReportService;

    @Autowired
    private XhsConsumeReportExportServiceImpl xhsConsumeReportExportService;

    @Autowired
    private XhsConsumeReportFeginService xhsConsumeReportFeginService;

    @PostMapping("/updateData")
    @PreAuthorize(prems = "xhs:consumeReport:updateData")
    public Result<String> updateData(@Valid @RequestBody XhsConsumeReportUpdateReqVo reqVo) {
        return xhsConsumeReportFeginService.updateData(reqVo);
    }

    @GetMapping("/syncStatus")
    @PreAuthorize(prems = "xhs:consumeReport:page")
    public Result<XhsConsumeReportSyncStatusRespVo> syncStatus() {
        return xhsConsumeReportFeginService.syncStatus();
    }

    /**
     * 分页
     * @param reqVo
     * @return
     */
    @PostMapping("/pageList")
    @PreAuthorize(prems = "xhs:consumeReport:page")
    public Result<Page<XhsConsumeReportStatisticsRespVo>> pageList(@Valid @RequestBody XhsConsumeReportReqVo reqVo, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(xhsConsumeReportService.queryPage(reqVo));
    }

    /**
     * 详情分页
     * @param reqVo
     * @return
     */
    @PostMapping("/detailList")
    @PreAuthorize(prems = "xhs:consumeReport:detail")
    public Result<Page<XhsConsumeReportStatisticsRespVo>> detailList(@Valid @RequestBody XhsConsumeReportReqVo reqVo) {
        if (reqVo.getSubAdvertiserId() == null) {
            return Result.error("广告账户id不能为空");
        }
        reqVo.setCustId(null);
        reqVo.setOpenSubject(null);
        reqVo.setSubAdvertiserName(null);
        return Result.success(xhsConsumeReportService.detailList(reqVo));
    }

    /**
     * 金额统计
     * @param reqVo
     * @return
     */
    @PostMapping("/amountStatistics")
    @PreAuthorize(prems = "xhs:consumeReport:page")
    public Result<XhsConsumeReportStatisticsRespVo> amountStatistics(@Valid @RequestBody XhsConsumeReportReqVo reqVo, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(xhsConsumeReportService.amountStatistics(reqVo));
    }


    /**
     * 导出消耗报表
     * @param reqVo
     * @return
     */
    @PostMapping("/exportList")
    @PreAuthorize(prems = "xhs:consumeReport:export")
    public Result<Boolean> exportList(@Valid @RequestBody XhsConsumeReportReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        //默认导出消耗列表
        reqVo.setExportType(reqVo.getExportType() != null ? reqVo.getExportType() : 1);
        ExportTypeEnum exportTypeEnum = reqVo.getExportType() == 1 ? ExportTypeEnum.XHS_CONSUME_REPORT_LIST : ExportTypeEnum.XHS_CONSUME_REPORT_DETAIL_LIST;
        return Result.success(xhsConsumeReportExportService.executeExport(reqVo, exportTypeEnum, userId, ExportXhsConsumeReportRecordVo.class, ExportSourceTypeEnum.RED));
    }

}
