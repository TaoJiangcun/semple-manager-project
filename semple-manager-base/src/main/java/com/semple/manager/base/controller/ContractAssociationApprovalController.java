package com.semple.manager.base.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportContractApprovalListRecordVo;
import com.semple.manager.base.bean.vo.ExportContractAssociationApprovalRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ContractAssociationApprovalExportServiceImpl;
import com.semple.manager.base.service.ContractAssociationApprovalService;
import com.semple.manager.base.vo.req.QueryContractAssociationApprovalReqVo;
import com.semple.manager.base.vo.req.SubmitContractAssociationApproval;
import com.semple.manager.base.vo.req.xhs.QueryContractApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryContractAssociationApprovalRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author feilong
 * @date 2026年02月05日 10:39
 * @description 关联或报备合同审批
 */
@RestController
@RequestMapping("/contractAssociationApproval")
public class ContractAssociationApprovalController {
    @Autowired
    private ContractAssociationApprovalService contractAssociationApprovalService;
    @Autowired
    private ContractAssociationApprovalExportServiceImpl contractAssociationApprovalExportService;

    @PostMapping("/submit")
    @PreAuthorize(prems = "contractAssociationApproval:submit")
    public Result<Boolean> syncContractApprovalInfo(@RequestHeader Long corporateId, @RequestHeader String userId,
                                                   @RequestBody SubmitContractAssociationApproval submitContractAssociationApproval) {
        submitContractAssociationApproval.setCorporateId(corporateId);

        return Result.success(contractAssociationApprovalService.submitApproval(submitContractAssociationApproval, userId));
    }

    @GetMapping("/callback/updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus) {
        return Result.success(contractAssociationApprovalService.updateApprovalStatus(approvalCode, approvalStatus));
    }

    @GetMapping("/findPage")
    @PreAuthorize(prems = "contractAssociationApproval:findPage")
    public Result<Page<QueryContractAssociationApprovalRespVo>> findPage(@RequestHeader Long corporateId, QueryContractAssociationApprovalReqVo queryContractAssociationApprovalReqVo) {
        queryContractAssociationApprovalReqVo.setCorporateId(corporateId);
        return Result.success(contractAssociationApprovalService.findPage(queryContractAssociationApprovalReqVo));
    }

    @GetMapping("/findPageByAdvSubConsume")
    public Result<Page<QueryContractAssociationApprovalRespVo>> findPageByAdvSubConsume(@RequestHeader Long corporateId,
                                                                                        @RequestParam(value = "advertiserEntityName", required = false) String advertiserEntityName,
                                                                                        @RequestParam("startDate") String startDate,
                                                                                        @RequestParam("endDate") String endDate,
                                                                                        @RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,
                                                                                        @RequestParam(value = "pageSize",defaultValue = "10") Integer pageSize) {
        return Result.success(contractAssociationApprovalService.findPageByAdvSubConsume(corporateId, advertiserEntityName, startDate, endDate, pageIndex, pageSize));
    }

    @GetMapping("/getCompanyPrincipal")
    @PreAuthorize(prems = "contractAssociationApproval:findPage")
    public Result<List<String>> getCompanyPrincipal(@RequestHeader Long corporateId) {
        return Result.success(contractAssociationApprovalService.getCompanyPrincipal(corporateId));
    }

    @GetMapping("/export")
    @PreAuthorize(prems = "contractAssociationApproval:export")
    public Result<Boolean> exportAdvancesApprovalList(@RequestHeader("corporateId") Long corporateId, @RequestHeader String userId, QueryContractAssociationApprovalReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(contractAssociationApprovalExportService.executeExport(reqVo, ExportTypeEnum.CONTRACT_ASSOCIATION_APPROVAL, userId, ExportContractAssociationApprovalRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }
}
