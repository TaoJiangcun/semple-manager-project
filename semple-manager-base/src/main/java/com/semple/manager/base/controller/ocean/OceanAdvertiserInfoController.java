package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportOceanAdvertiserInfoRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.OceanAdvertiserInfoExportServiceImpl;
import com.semple.manager.base.service.ocean.OceanAdvertiserInfoService;
import com.semple.manager.base.vo.req.QueryOceanAdvertiserInfoReqVo;
import com.semple.manager.base.vo.resp.QueryOceanAdvertiserInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author feilong
 * @date 2025年06月04日 15:45
 * @description
 */
@RestController
@RequestMapping("/oceanAdvertiserInfo")
public class OceanAdvertiserInfoController {
    @Autowired
    private OceanAdvertiserInfoService oceanAdvertiserInfoService;
    @Autowired
    private OceanAdvertiserInfoExportServiceImpl  oceanAdvertiserInfoExportService;

    @GetMapping("/find/page")
    @PreAuthorize(prems = "oceanAdvertiserInfo:page")
    public Result<Page<QueryOceanAdvertiserInfoRespVo>> findPage(@RequestHeader Long corporateId, @RequestParam(required = false,value = "walletId") Long walletId,
                                                         @RequestParam(required = false,value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                         @RequestParam(required = false,value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(oceanAdvertiserInfoService.findPage(corporateId, walletId,null, pageIndex, pageSize));
    }

    @GetMapping("/find/detail")
    @PreAuthorize(prems = "oceanAdvertiserInfo:detail")
    public Result<Page<QueryOceanAdvertiserInfoRespVo>> findDetail(@RequestHeader Long corporateId, @RequestParam(required = false,value = "walletId") Long walletId,
                                                                   @RequestParam(required = false,value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                   @RequestParam(required = false,value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(oceanAdvertiserInfoService.findById(corporateId, walletId, pageIndex, pageSize));
    }

    @PostMapping("/export")
    @PreAuthorize(prems = "oceanAdvertiserInfo:export")
    public Result<Boolean> exportInvoiceApprovalRecord(@RequestHeader Long corporateId, @RequestHeader String userId, @RequestBody QueryOceanAdvertiserInfoReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(oceanAdvertiserInfoExportService.executeExport(reqVo, ExportTypeEnum.OCEAN_ADVERTISER_INFO_LIST, userId, ExportOceanAdvertiserInfoRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }

    @GetMapping("/sync/task")
    public Result<String> syncTask() {
        oceanAdvertiserInfoService.syncTask();
        return Result.success();
    }
}
