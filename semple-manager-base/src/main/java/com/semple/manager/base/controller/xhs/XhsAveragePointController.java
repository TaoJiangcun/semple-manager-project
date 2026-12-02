package com.semple.manager.base.controller.xhs;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.xhs.vo.ExportXhsAveragePointRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.xhs.XhsAveragePointExportServiceImpl;
import com.semple.manager.base.service.xhs.XhsAveragePointService;
import com.semple.manager.base.vo.req.xhs.XhsAveragePointReqVo;
import com.semple.manager.report.vo.resp.XhsAveragePointRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年09月16日 10:32
 * @description
 */
@RestController
@RequestMapping("/xhs/xhsAveragePoint")
public class XhsAveragePointController {
    @Autowired
    private XhsAveragePointService xhsAveragePointService;
    @Autowired
    private XhsAveragePointExportServiceImpl xhsAveragePointExportService;
    @GetMapping("/getXhsAveragePoints")
    @PreAuthorize(prems = "xhs:consumeReport:page")
    public Result<List<XhsAveragePointRespVo>> getXhsDailyConsumptionList(
            @RequestHeader("corporateId") Long corporateId,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(value = "startDate", required = false ) Date startDate,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(value = "endDate", required = false ) Date endDate,
            @RequestParam(value = "timeType", required = false, defaultValue = "1") Integer timeType
    ){
        return Result.success(xhsAveragePointService.getXhsAveragePoints(corporateId, startDate, endDate, timeType));
    }

    @GetMapping("/export")
    @PreAuthorize(prems = "xhs:consumeReport:export")
    public Result<Boolean> exportData(XhsAveragePointReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(xhsAveragePointExportService.executeExport(reqVo, ExportTypeEnum.XHS_AVERAGE_POINT_LIST, userId, ExportXhsAveragePointRecordVo.class, ExportSourceTypeEnum.RED));
    }
}
