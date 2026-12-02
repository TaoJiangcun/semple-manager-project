package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportAdvancesApprovalRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.AdvancesApprovalExportServiceImpl;
import com.semple.manager.base.export.service.ocean.AdvancesInfoDataDetailExportServiceImpl;
import com.semple.manager.base.service.ocean.AdvancesApprovalService;
import com.semple.manager.base.vo.req.AddAdvancesApprovalReqVo;
import com.semple.manager.base.vo.req.QueryAdvancesInfoPageReqVo;
import com.semple.manager.base.vo.req.UpdateAdvancesStatusReqVo;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;

/**
 * @author longfei
 * @classname AdvancesApprovalController
 * @date 2024-10-17 09:39
 * @description 垫款审批
 */
@RestController
@RequestMapping("/advancesApproval")
public class AdvancesApprovalController {
    @Autowired
    private AdvancesApprovalService advancesApprovalService;

    @Autowired
    private AdvancesApprovalExportServiceImpl adancesApprovalExportService;;

    @Autowired
    private AdvancesInfoDataDetailExportServiceImpl adancesInfoDataDetailExportService;

    /**
     * @param addAdvancesApprovalReqVo 提交参数
     * @param corporateId
     * @param userId
     * @author longfei
     * @date 2024-10-26 14:28:46
     * @description 提交审批
     */
    @PostMapping("/submitApproval")
    @PreAuthorize(prems = "advances:submit")
    public Result<Boolean> submitApproval(
            @Valid @RequestBody AddAdvancesApprovalReqVo addAdvancesApprovalReqVo,
            @RequestHeader Long corporateId,
            @RequestHeader String userId) {
        return Result.success(advancesApprovalService.submitApproval(addAdvancesApprovalReqVo, corporateId, userId));
    }

    @PutMapping("/invalid")
    @PreAuthorize(prems = "advances:invalid")
    public Result<Boolean> updateAdvancesStatusInvalid(@Valid @RequestBody UpdateAdvancesStatusReqVo updateAdvancesStatusReqVo, @RequestHeader String userId) {
        return Result.success(advancesApprovalService.updateAdvancesStatusInvalid(updateAdvancesStatusReqVo, userId));
    }

    @GetMapping("/callback/updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestParam String approvalCode, @RequestParam String approvalStatus) {
        return Result.success(advancesApprovalService.updateApprovalStatus(approvalCode, approvalStatus));
    }

    @GetMapping("/updateEffectiveStatusById")
    public Result<Boolean> updateEffectiveStatusById(@RequestParam("id") Long id) {
        return Result.success(advancesApprovalService.updateEffectiveStatusById(id));
    }

    /**
     * @param id 记录id
     * @author longfei
     * @date 2024-10-26 14:25:31
     * description 定时任校验
     */
    @GetMapping("/internal/scheduledTaskCheck")
    public Result<Boolean> scheduledTaskCheck(@RequestParam Long id) {
        return Result.success(advancesApprovalService.ScheduledTaskCheck(id));
    }

    @GetMapping("/find/detail/{custId}")
    @PreAuthorize(prems = "advances:find")
    public Result<QueryAdvancesApprovalRespVo> findAdvancesApprovalById(@PathVariable String custId) {
        return Result.success(advancesApprovalService.getAdvancesApprovalByCustId(custId));
    }

//    @GetMapping("/find/advancesUsedAmount")
//    @PreAuthorize(prems = "advances:find")
//    public Result<BigDecimal> findAdvancesUsedAmount() {
//        return Result.success(advancesApprovalService.getAdvancesUsedAmount());
//    }

    @GetMapping("/find/page/advancesInfos")
    @PreAuthorize(prems = "advances:info:find")
    public Result<Page<QueryAdvancesInfoRespVo>> findAdvancesInfoPage(@RequestHeader("corporateId") Long corporateId, QueryAdvancesInfoPageReqVo param) {
        param.setCorporateId(corporateId);
        return Result.success(advancesApprovalService.queryAdvancesInfoPage(param));
    }


    @GetMapping("/queryAdvancesInfoTitle")
    @PreAuthorize(prems = "advances:info:find")
    public Result<QueryAdvancesInfoTitleSumRespVo> queryAdvancesInfoTitle(@RequestHeader("corporateId") Long corporateId, QueryAdvancesInfoPageReqVo param) {
        param.setCorporateId(corporateId);
        return Result.success(advancesApprovalService.queryAdvancesInfoTitle(param));
    }

    @GetMapping("/find/page/advancesInfoDataDetail")
    @PreAuthorize(prems = "advances:info:find")
    public Result<Page<QueryAdvancesInfoDataDetailRespVo>> queryAdvancesInfoDataDetailPage(@RequestHeader("corporateId")Long corporateId, QueryAdvancesInfoPageReqVo param){
        param.setCorporateId(corporateId);
        return Result.success(advancesApprovalService.queryAdvancesInfoDataDetailPage(param));
    }
     /**
       * @author feilong
       * @date 2026-03-27 11:14:26
       * @description导出垫款明细数据明细
       */
    @GetMapping("/export/advancesInfoDataDetail")
    @PreAuthorize(prems = "advances:export")
    public Result<Boolean> exportAdvancesInfoDataDetaill(@RequestHeader("corporateId") Long corporateId, @RequestHeader String userId, QueryAdvancesInfoPageReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(adancesInfoDataDetailExportService.executeExport(reqVo, ExportTypeEnum.ADVANCES_DATA_DETAIL_LIST, userId, ExportAdvancesInfoDataDetailRespVo.class, ExportSourceTypeEnum.OCEAN));
    }

    @GetMapping("/find/page/advancesApproval")
    @PreAuthorize(prems = "advances:find")
    public Result<Page<QueryAdvancesApprovalRespVo>> findAdvancesApprovalPage(@RequestParam(required = false) String approvalStatusCode,
                                                                              @RequestParam Integer pageIndex,
                                                                              @RequestParam Integer pageSize,
                                                                              @RequestParam(value = "advanceCustId", required = false) String advanceCustId,
                                                                              @RequestHeader("corporateId") Long corporateId) {
        return Result.success(advancesApprovalService.queryAdvancesApprovalPage(corporateId, advanceCustId, approvalStatusCode, pageIndex, pageSize));
    }

    /**
     * 导出垫款明细
     * @param corporateId
     * @return
     */
    @GetMapping("/exportAdvancesApproval")
    @PreAuthorize(prems = "advances:export")
    public Result<Boolean> exportAdvancesApproval(@RequestHeader("corporateId") Long corporateId, @RequestHeader String userId, QueryAdvancesInfoPageReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(adancesApprovalExportService.executeExport(reqVo, ExportTypeEnum.ADVANCES_APPROVAL_OPEN, userId, ExportAdvancesApprovalRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }




    @GetMapping("/updateAdvancesUsedAmount")
    public Result<Boolean> updateAdvancesUsedAmount(@RequestParam("reserveAcctId") String reserveAcctId,@RequestParam("amount") BigDecimal amount,@RequestParam("tranAmount") BigDecimal tranAmount,@RequestParam(value = "updateBy",required = false) String updateBy){
        return Result.success(advancesApprovalService.updateAdvancesUsedAmount(reserveAcctId, amount,tranAmount, updateBy));
    }

}
