package com.semple.manager.base.controller.xhs;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.xhs.vo.ExportXhsAveragePointRecordVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsDailyConsumptionRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.xhs.XhsDailyConsumptionExportServiceImpl;
import com.semple.manager.base.service.xhs.XhsDailyConsumptionService;
import com.semple.manager.base.vo.req.xhs.XhsAveragePointReqVo;
import com.semple.manager.base.vo.req.xhs.XhsDailyConsumptionReqVo;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年09月16日 9:16
 * @description
 */
@RestController
@RequestMapping("/xhs/dailyConsumption")
public class XhsDailyConsumptionController {
    @Autowired
    private XhsDailyConsumptionService xhsDailyConsumptionService;

    @Autowired
    private XhsDailyConsumptionExportServiceImpl xhsDailyConsumptionExportService;

    @GetMapping("/getXhsDailyConsumptionList")
    @PreAuthorize(prems = "xhs:consumeReport:page")
    public Result<List<XhsDailyConsumptionRespVo>> getXhsDailyConsumptionList(
            @RequestHeader("corporateId") Long corporateId,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(value = "startDate", required = false ) Date startDate,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(value = "endDate", required = false ) Date endDate,
            @RequestParam(value = "timeType", required = false, defaultValue = "1") Integer timeType
    ){
        return Result.success(xhsDailyConsumptionService.getXhsDailyConsumptionList(corporateId, startDate, endDate, timeType));
    }

    @GetMapping("/getXhsDailyConsumptionSumFee")
    @PreAuthorize(prems = "xhs:consumeReport:page")
    public Result<BigDecimal> getXhsDailyConsumptionSumFee(
            @RequestHeader("corporateId") Long corporateId,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(value = "startDate", required = false ) Date startDate,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(value = "endDate", required = false ) Date endDate,
            @RequestParam(value = "timeType", required = false, defaultValue = "1") Integer timeType
    ){
        return Result.success(xhsDailyConsumptionService.getXhsDailyConsumptionSumFee(corporateId, startDate, endDate, timeType));
    }
    @GetMapping("/export")
    @PreAuthorize(prems = "xhs:consumeReport:export")
    public Result<Boolean> exportData(XhsDailyConsumptionReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(xhsDailyConsumptionExportService.executeExport(reqVo, ExportTypeEnum.XHS_CONSUMPTION_LIST, userId, ExportXhsDailyConsumptionRecordVo.class, ExportSourceTypeEnum.RED));
    }


}
