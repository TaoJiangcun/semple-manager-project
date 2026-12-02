package com.semple.manager.base.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportContractApprovalListRecordVo;
import com.semple.manager.base.bean.vo.ExportContractApprovalRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ContractApprovalExportServiceImpl;
import com.semple.manager.base.export.service.ContractApprovalListExportServiceImpl;
import com.semple.manager.base.service.ContractApprovalService;
import com.semple.manager.base.vo.req.AddContractApprovalArchiveWarningTime;
import com.semple.manager.base.vo.req.ReuseContractReqVo;
import com.semple.manager.base.vo.req.xhs.QueryContractApprovalReqVo;
import com.semple.manager.base.vo.resp.QueryContractApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryTotalRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author feilong
 * @date 2025年11月20日 17:11
 * @description
 */
@RestController
@RequestMapping("/contractApproval")
public class ContractApprovalController {
    @Autowired
    private ContractApprovalService contractApprovalService;
    @Autowired
    private ContractApprovalListExportServiceImpl  contractApprovalListExportService;
    @Autowired
    private ContractApprovalExportServiceImpl contractApprovalExportService;

    @GetMapping("/syncContractApprovalInfo")
    public Result<String> syncContractApprovalInfo(@RequestParam Long corporateId, @RequestParam String instanceCode, @RequestParam String approvalCode) {
        contractApprovalService.syncContractApprovalInfo(corporateId, instanceCode, approvalCode);
        return Result.success("同步成功");
    }
    
    @GetMapping("/getCustPrincipalList")
    public Result<List<String>> getCustPrincipalList(@RequestHeader Long corporateId, @RequestParam("type") Integer type) {
        return Result.success(contractApprovalService.getCustPrincipalList(corporateId, type));
    }

    @GetMapping("/getCompanyPrincipal")
    public Result<List<String>> getCompanyPrincipal(@RequestHeader Long corporateId,@RequestParam("type") Integer type) {
        return Result.success(contractApprovalService.getCompanyPrincipal(corporateId, type));
    }

    @GetMapping("/getPlatformName")
    public Result<List<String>> getPlatformName(@RequestHeader Long corporateId,@RequestParam("type") Integer type) {
        return Result.success(contractApprovalService.getPlatformName(corporateId, type));
    }

    @GetMapping("/getArchiveWarningTime")
    @PreAuthorize(prems = "contractApproval:archiveWarningTime")
    public Result<Integer> getArchiveWarningTime(@RequestHeader Long corporateId) {
        Integer archiveWarningTime = contractApprovalService.getArchiveWarningTime(corporateId);
        return Result.success(archiveWarningTime);
    }

    @PostMapping("/setArchiveWarningTime")
    @PreAuthorize(prems = "contractApproval:archiveWarningTime")
    public Result<Boolean> setArchiveWarningTime(@RequestHeader Long corporateId, @RequestHeader String userId, @RequestBody AddContractApprovalArchiveWarningTime req) {
       return Result.success(contractApprovalService.setArchiveWarningTime(corporateId, req.getArchiveWarningTime(), userId));
    }

    @GetMapping("/findApprovalPage")
    @PreAuthorize(prems = "contractApproval:findApprovalPage")
    public Result<Page<QueryContractApprovalRespVo>> findApprovalPage(@RequestHeader Long corporateId,
                                                                      @RequestParam(required = false) String approvalStatusCode,
                                                                      @RequestParam(required = false) String platformName,
                                                                      @RequestParam(required = false) String custId,
                                                                      @RequestParam(required = false) String companyPrincipa,
                                                                      @RequestParam(required = false) String custPrincipal,
                                                                      @RequestParam(required = false) String applicantId,
                                                                      @RequestParam(required = false, defaultValue = "1") Integer pageIndex,
                                                                      @RequestParam(required = false, defaultValue = "10")Integer pageSize) {
        return Result.success(contractApprovalService.findApprovalPage(corporateId, approvalStatusCode, platformName, custId, companyPrincipa, custPrincipal, applicantId, pageIndex, pageSize));
    }

    @GetMapping("/findListPage")
    @PreAuthorize(prems = "contractApproval:findListPage")
    public Result<Page<QueryContractApprovalRespVo>> findListPage(@RequestHeader Long corporateId,
                                                                  @RequestParam(required = false) Long id,
                                                                  @RequestParam(required = false) Integer contractStatus,
                                                                  @RequestParam(required = false) String platformName,
                                                                  @RequestParam(required = false) String custId,
                                                                  @RequestParam(required = false) String companyPrincipa,
                                                                  @RequestParam(required = false) String custPrincipal,
                                                                  @RequestParam(required = false) String applicantId,
                                                                  @RequestParam(required = false, defaultValue = "1") Integer pageIndex,
                                                                  @RequestParam(required = false, defaultValue = "10")Integer pageSize){
        return Result.success(contractApprovalService.findListPage(id,corporateId, contractStatus, platformName, custId, companyPrincipa, custPrincipal, applicantId, pageIndex, pageSize));
    }

     /**
       * @author feilong
       * @date 2026/2/10 17:46
       * @description 主体消耗直客合同列表接口
       */
    @GetMapping("/findPageByAdvSubConsume")
    public Result<Page<QueryContractApprovalRespVo>> findPageByAdvSubConsume(@RequestHeader Long corporateId,
                                                                             @RequestParam(required = false) String custPrincipal,
                                                                             @RequestParam("startDate") String startDate,
                                                                             @RequestParam("endDate") String endDate,
                                                                             @RequestParam(required = false, defaultValue = "1") Integer pageIndex,
                                                                             @RequestParam(required = false, defaultValue = "10")Integer pageSize){
        return Result.success(contractApprovalService.findPageByAdvSubConsume(corporateId,custPrincipal,startDate, endDate, pageIndex, pageSize));
    }

    @GetMapping("/export/contract/list")
    @PreAuthorize(prems = "contractApproval:export:list")
    public Result<Boolean> exportAdvancesApprovalList(@RequestHeader("corporateId") Long corporateId, @RequestHeader String userId, QueryContractApprovalReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(contractApprovalListExportService.executeExport(reqVo, ExportTypeEnum.CONTRACT_LIST, userId, ExportContractApprovalListRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }

    @GetMapping("/export/contract/approval")
    @PreAuthorize(prems = "contractApproval:export:approval")
    public Result<Boolean> exportAdvancesApproval(@RequestHeader("corporateId") Long corporateId, @RequestHeader String userId, QueryContractApprovalReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(contractApprovalExportService.executeExport(reqVo, ExportTypeEnum.CONTRACT_APPROVAL_LIST, userId, ExportContractApprovalRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }



    @GetMapping("/findByCustId/{custId}")
    public Result<QueryTotalRespVo> findByCustId(@PathVariable String custId) {
        return Result.success(contractApprovalService.findByCustId(custId));
    }

    @GetMapping("/findByCustIdPage")
    public Result<Page<QueryContractApprovalRespVo>> findByCustIdPage(@RequestHeader Long corporateId,
                                                                      @RequestParam(value = "custId", required = false) String custId,
                                                                      @RequestParam(value = "custPrincipal", required = false) String custPrincipal,
                                                                      @RequestParam(value = "contractStatus", required = false) List<Integer> contractStatus,
                                                                      @RequestParam(value = "pageIndex", required = false, defaultValue = "1") Integer pageIndex,
                                                                      @RequestParam(value = "pageSize", required = false, defaultValue = "10")Integer pageSize) {

        return Result.success(contractApprovalService.findByCustIdPage(corporateId, custId,custPrincipal, contractStatus, pageIndex, pageSize));
    }

    @GetMapping("/findBycompanyPrincipalAndCustPrincipal")
    public Result<List<QueryContractApprovalRespVo>> findBycompanyPrincipalAndCustPrincipal(@RequestHeader Long corporateId,
                                                                                      @RequestParam String companyPrincipal,
                                                                                      @RequestParam String custPrincipal) {
        return Result.success(contractApprovalService.findBycompanyPrincipalAndCustPrincipal(corporateId, companyPrincipal, custPrincipal));
    }


    @PostMapping("/endContract/{id}")
    @PreAuthorize(prems = "contractApproval:endContract")
    public Result<Boolean> endContract(@PathVariable Long id, @RequestHeader String userId) {
        return Result.success(contractApprovalService.endContract(id, userId));
    }
    @PostMapping("/reuseContract")
    @PreAuthorize(prems = "contractApproval:reuseContract")
    public Result<Boolean> reuseContract(@RequestHeader String userId, @RequestBody ReuseContractReqVo reqVo) {
        return Result.success(contractApprovalService.reuseContract(reqVo, userId));
    }

    @GetMapping("/taskCheck")
    public Result<String> taskCheck() {
        contractApprovalService.checkTask();
        return Result.success("任务执行成功");
    }
}
