package com.semple.manager.base.controller.xhs;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.xhs.vo.ExportXhsDailyConsumptionRecordVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsDailyConsumptionSubjectRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.xhs.XhsDailyConsumptionExportSubjectServiceImpl;
import com.semple.manager.base.service.xhs.XhsDailyConsumptionSubjectService;
import com.semple.manager.base.vo.req.xhs.XhsDailyConsumptionReqVo;
import com.semple.manager.base.vo.req.xhs.XhsDailyConsumptionSubjectReqVo;
import com.semple.manager.report.vo.resp.XhsDailyConsumptionSubjectRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年09月16日 9:08
 * @description
 */
@RestController
@RequestMapping("/xhs/dailyConsumptionSubject")
public class XhsDailyConsumptionSubjectController {
    @Autowired
    private XhsDailyConsumptionSubjectService xhsDailyConsumptionSubjectService;

    @Autowired
    private XhsDailyConsumptionExportSubjectServiceImpl xhsDailyConsumptionExportSubjectService;
    @GetMapping("/getXhsDailyConsumptionSubject")
    @PreAuthorize(prems = "xhs:consumeReport:page")
    public Result<List<XhsDailyConsumptionSubjectRespVo>> getXhsDailyConsumptionSubject(
            @RequestHeader("corporateId") Long corporateId,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(value = "startDate", required = false ) Date startDate,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(value = "endDate", required = false ) Date endDate,
            @RequestParam(value = "type",defaultValue = "1") Integer type
    ){
        return Result.success(xhsDailyConsumptionSubjectService.getXhsDailyConsumptionSubject(corporateId,startDate, endDate, type));
    }

    @GetMapping("/export")
    @PreAuthorize(prems = "xhs:consumeReport:export")
    public Result<Boolean> exportData(XhsDailyConsumptionSubjectReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        ExportTypeEnum exportTypeEnum = reqVo.getType() == 1 ? ExportTypeEnum.XHS_HAS_CONSUMPTION_SUBJECT_LIST : ExportTypeEnum.XHS_3k_CONSUMPTION_SUBJECT_LIST;
        Class clazz = reqVo.getType()==1 ? ExportXhsDailyConsumptionSubjectRecordVo.class : ExportXhsDailyConsumptionSubjectRecordVo.class;
        return Result.success(xhsDailyConsumptionExportSubjectService.executeExport(reqVo, exportTypeEnum, userId, clazz, ExportSourceTypeEnum.RED));
    }
}
