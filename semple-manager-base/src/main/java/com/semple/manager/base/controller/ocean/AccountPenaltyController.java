package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportAccountPenaltyRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.AccountPenaltyExportServiceImpl;
import com.semple.manager.base.service.ocean.AccountPenaltyService;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.QueryAccountPenaltyRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author feilong
 * @date 2025年07月30日 18:14
 * @description
 */
@RestController
@RequestMapping("/accountPenalty")
public class AccountPenaltyController {
    @Autowired
    private AccountPenaltyService accountPenaltyService;
    @Autowired
    private AccountPenaltyExportServiceImpl accountPenaltyExportService;

    @PostMapping(value = "/add")
    @PreAuthorize(prems = "accountPenalty:add")
    public Result<Boolean> addAccountPenalty(@RequestHeader Long corporateId, @RequestHeader String userId, @Validated @RequestBody AddAccountPenaltyReqVo reqVo) {
        return Result.success(accountPenaltyService.addAccountPenalty(corporateId, userId,reqVo));
    }

    @GetMapping(value = "/find/page")
    @PreAuthorize(prems = "accountPenalty:find:page")
    public Result<Page<QueryAccountPenaltyRespVo>> findPage(@RequestHeader("corporateId") Long corporateId,
                                                            @RequestParam(value = "approvalStatus", required = false) Integer approvalStatus,
                                                            @RequestParam(value = "custId", required = false) String custId,
                                                            @RequestParam(value = "advertiserName", required = false) String advertiserName,
                                                            @RequestParam(value = "id", required = false) String id,
                                                            @RequestParam(value = "pageIndex",defaultValue = "1", required = false) Integer pageIndex,
                                                            @RequestParam(value = "pageSize",defaultValue = "10", required = false) Integer pageSize) {
        return Result.success(accountPenaltyService.findPage(corporateId, approvalStatus,custId, advertiserName,id, pageIndex, pageSize));
    }

    @PostMapping(value = "updateApprovalStatus")
    @PreAuthorize(prems = "accountPenalty:updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(
            @RequestHeader Long corporateId,
            @RequestHeader String userId,
            @Validated @RequestBody UpdateAccountPenaltyApprovalStatusReqVo reqVo) {
        reqVo.setUpdateUser(userId);
        return Result.success(accountPenaltyService.updateApprovalStatus(corporateId, reqVo));
    }

    @GetMapping("/importAccountPenalty")
    @PreAuthorize(prems = "accountPenalty:import")
    public Result<String> importSupplementExcel(@RequestHeader String userId,
                                                @RequestHeader Long corporateId,
                                                @RequestParam String fileName) {
        accountPenaltyService.importAccountPenalty(userId, corporateId, fileName);
        return Result.success();
    }

    @PostMapping("/export/accountPenaltyRecord")
    @PreAuthorize(prems = "accountPenalty:export")
    public Result<Boolean> exportAccountPenaltyRecord(@RequestHeader Long corporateId, @RequestHeader String userId, @RequestBody QueryAccountPenaltyReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(accountPenaltyExportService.executeExport(reqVo, ExportTypeEnum.ACCOUNT_PENALTY_LIST, userId, ExportAccountPenaltyRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }
}
