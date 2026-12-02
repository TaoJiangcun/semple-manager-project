package com.semple.manager.base.controller.ocean;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportServiceSettleDrafRecordVo;
import com.semple.manager.base.bean.vo.ExportServiceSettleRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.ServiceFeesSettleExportDrafServiceImpl;
import com.semple.manager.base.export.service.ocean.ServiceFeesSettleExportServiceImpl;
import com.semple.manager.base.service.ocean.ServiceFeesSettleService;
import com.semple.manager.base.vo.req.AddServiceSettleReqVo;
import com.semple.manager.base.vo.req.QuerySettleListReqVo;
import com.semple.manager.base.vo.req.UpdateServiceSettleReqVo;
import com.semple.manager.base.vo.resp.SettleListRespVo;
import com.semple.manager.base.vo.resp.SettlePageTitleSumRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/****
 * @Description: 代运营结算
 * @Author: aofaming
 * @Date: 2025/8/6 16:05
 */

@RestController
@RequestMapping("/settle/")
public class ServiceFeesSettleController {




    @Autowired
    private ServiceFeesSettleService serviceFeesSettleService;


    @Autowired
    private ServiceFeesSettleExportServiceImpl serviceFeesSettleExportService;


    @Autowired
    private ServiceFeesSettleExportDrafServiceImpl serviceFeesSettleExportDrafService;

    /***
     * 添加运营结算记录
     * @param reqVo
     * @return
     */
    @PostMapping("add")
    @PreAuthorize(prems = "service:settle:add")
    public Result  add(@RequestBody AddServiceSettleReqVo reqVo){
        return Result.success(serviceFeesSettleService.add(reqVo));
    }


    /***
     * 查询结算列表
     * @param reqVo
     * @param corporateId
     * @return
     */
    @PostMapping("queryList")
    @PreAuthorize(prems = "service:settle:queryList")
    public Result<Page<SettleListRespVo>> queryList(@RequestBody @Valid QuerySettleListReqVo reqVo, @RequestHeader Long corporateId){
        reqVo.setCorporateId(corporateId);
        return Result.success(serviceFeesSettleService.queryList(reqVo));
    }

    /***
     * 获取结算列表统计数据
     * @param reqVo
     * @param corporateId
     * @return
     */
    @GetMapping("queryPageTitleCount")
    @PreAuthorize(prems = "service:settle:queryList")
    public Result<SettlePageTitleSumRespVo> queryPageTitleCount(QuerySettleListReqVo reqVo, @RequestHeader Long corporateId){
        reqVo.setCorporateId(corporateId);
        return Result.success(serviceFeesSettleService.queryPageTitleCount(reqVo));
    }


    @GetMapping("queryById")
    public Result<SettleListRespVo> queryById(@RequestParam String id){
        return Result.success(serviceFeesSettleService.queryById(id));
    }


    /***
     * 删除结算记录
     * @param id
     * @return
     */
    @DeleteMapping("delete/{id}")
    @PreAuthorize(prems = "service:settle:delete")
    public Result delete(@PathVariable String id){
        return Result.success(serviceFeesSettleService.deleteById(id));
    }




    @PostMapping("udpate")
    @PreAuthorize(prems = "service:settle:udpate")
    public Result update(@RequestBody UpdateServiceSettleReqVo reqVo){
        return Result.success(serviceFeesSettleService.update(reqVo));
    }


    /**
     * 提交审批
     * @return
     */
    @GetMapping("submitApproval/{id}")
    @PreAuthorize(prems = "service:settle:submitApproval")
    public Result<Boolean>  submitApproval(@PathVariable String id, @RequestHeader Long corporateId){
        return Result.success(serviceFeesSettleService.submitApproval(id,corporateId));
    }


    /****
     * 审批
     * @param id
     * @param approvalStatus
     * @param corporateId
     * @return
     */
    @GetMapping("approval/{id}/{approvalStatus}")
    @PreAuthorize(prems = "service:settle:approval")
    public Result  approval(@PathVariable String id, @PathVariable String approvalStatus, @RequestHeader Long corporateId){
        serviceFeesSettleService.approval(id,approvalStatus,corporateId);
        return Result.success();
    }


    /***
     * 结算列表导出
     * @param reqVo
     * @param userId
     * @param corporateId
     * @return
     */
    @PostMapping("export")
    @PreAuthorize(prems = "service:settle:export")
    public Result<Boolean> export(@RequestBody QuerySettleListReqVo reqVo, @RequestHeader String userId,@RequestHeader Long corporateId){
        reqVo.setCorporateId(corporateId);
        reqVo.setIsDraft("0");
        return Result.success(serviceFeesSettleExportService.executeExport(reqVo, ExportTypeEnum.SERVICE_SETTLE_LIST, userId, ExportServiceSettleRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }



    /***
     * 结算列表导出
     * @param reqVo
     * @param userId
     * @param corporateId
     * @return
     */
    @PostMapping("export/draft")
    @PreAuthorize(prems = "service:settle:export:draft")
    public Result<Boolean> exportDraft(@RequestBody QuerySettleListReqVo reqVo, @RequestHeader String userId,@RequestHeader Long corporateId){
        reqVo.setCorporateId(corporateId);
        reqVo.setIsDraft("1");
        return Result.success(serviceFeesSettleExportDrafService.executeExport(reqVo, ExportTypeEnum.SERVICE_SETTLE_DRAFT_LIST, userId, ExportServiceSettleDrafRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }
}
