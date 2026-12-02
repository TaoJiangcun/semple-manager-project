package com.semple.manager.base.controller.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportHistoryRebateInfoRecordVo;
import com.semple.manager.base.bean.vo.ExportXhsHistoryRebateInfoRecordVo;
import com.semple.manager.base.bean.xhs.vo.ExportXhsRebateInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.export.service.xhs.XhsHistoryRebateInfoExportServiceImpl;
import com.semple.manager.base.export.service.xhs.XhsRebateInfoExportServiceImpl;
import com.semple.manager.base.service.xhs.XhsRebateInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.QueryHistoryRebateInfoExportReqVo;
import com.semple.manager.base.vo.req.xhs.QueryXhsRebateInfoListReqVo;
import com.semple.manager.base.vo.req.xhs.XhsRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryHistoryRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * @author feilong
 * @date 2025年03月26日 13:52
 * @description
 */
@RestController
@RequestMapping("/xhs/rebateInfo")
public class XhsRebateInfoController {
    @Autowired
    private XhsRebateInfoService xhsRebateInfoService;

    @Autowired
    private XhsRebateInfoExportServiceImpl xhsRebateInfoExportService;

    @Autowired
    private XhsHistoryRebateInfoExportServiceImpl xhsHistoryRebateInfoExportService;

    @DeleteMapping("/{id}")
    @PreAuthorize(prems = "xhs:rebateInfo:deletebyId")
    public Result<String> delete(@PathVariable("id") Long id, @RequestHeader("userId") String userId) {
        if (!xhsRebateInfoService.delete(id, userId)) {
            throw new BaseServiceException(ExceptionEnum.DELETE_ERROR);
        }
        return Result.success("删除成功");
    }

    @PostMapping("/updateEffectiveStatusById")
    public Result<String> updateEffectiveStatusById(@RequestParam("id") Long id) {
        if (!xhsRebateInfoService.updateEffectiveStatusById(id)) {
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("更新成功");
    }

    @PostMapping("/find/page")
    @PreAuthorize(prems = "xhs:rebateInfo:find")
    public Result<Page<QueryXhsRebateInfoRespVo>> find(
            @RequestHeader Long corporateId,
            @RequestBody @Valid XhsRebateInfoReqVo reqVo
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success( xhsRebateInfoService.findPage(reqVo));
    }

    @PostMapping("/exportData")
    @PreAuthorize(prems = "xhs:rebate:exportData")
    public Result<Boolean> exportData(
            @RequestBody @Valid XhsRebateInfoReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success(xhsRebateInfoExportService.executeExport(reqVo, ExportTypeEnum.XHS_REBATE_INFO_LIST, userId, ExportXhsRebateInfoVo.class, ExportSourceTypeEnum.RED));
    }

    @PostMapping("/find/list")
    public Result<List<QueryXhsRebateInfoRespVo>> findList(@RequestHeader Long corporateId,
                                                           @RequestBody QueryXhsRebateInfoListReqVo reqVo) {
        return Result.success(xhsRebateInfoService.findList(corporateId, reqVo.getCustId(), reqVo.getSubAdvertiserIds()));
    }

    @GetMapping("/find/findGroupByEffectiveStatusCount")
    public Result<List<QueryRebateEffectiveStatusCountRespVo>> findGroupByEffectiveStatusCount(@RequestHeader Long corporateId,
                                                                                               @RequestParam(value = "custId", required = false) Long custId,
                                                                                               @RequestParam(value = "rePointId", required = false) String rePointId) {
        return Result.success(xhsRebateInfoService.findGroupByEffectiveStatusCount(corporateId,custId,rePointId));
    }

    /**
     * 根据广告账户id列表查询
     * @param custId
     * @param advertiserAcctInfoIds
     * @return
     */
    @GetMapping("/find/queryBySubAdvertiserIds")
    public Result<List<QueryXhsRebateInfoRespVo>> queryBySubAdvertiserIds(@RequestParam(required = false) String custId,
                                                                          @RequestParam(required = false) String advertiserAcctInfoIds) {
        return Result.success(xhsRebateInfoService.queryBySubAdvertiserIds(custId, advertiserAcctInfoIds));
    }

    /**
     * 小红书返点明细
     * @param corporateId
     * @param param
     * @return
     */
    @PostMapping("/queryHistoryRebateInfo")
    @PreAuthorize(prems = "xhs:rebateInfo:queryHistoryRebateInfo")
    public Result<Page<QueryHistoryRebateInfoRespVo>> queryHistoryRebateInfo(@RequestHeader Long corporateId, @RequestBody QueryHistoryRebateInfoExportReqVo param) {
        param.setCorporateId(corporateId);
        return Result.success(xhsRebateInfoService.queryHistoryRebateInfo(param));
    }

    /**
     * 小红书返点明细导出
     * @param corporateId
     * @param userId
     * @param reqVo
     * @return
     */
    @PostMapping("/export/queryHistoryRebateInfo")
    @PreAuthorize(prems = "xhs:rebateInfo:queryHistoryRebateInfo")
    public Result<Boolean> exportCustInfoRecord(@RequestHeader Long corporateId, @RequestHeader String userId, @RequestBody QueryHistoryRebateInfoExportReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(xhsHistoryRebateInfoExportService.executeExport(reqVo, ExportTypeEnum.HISTORY_REBATE_INFO_LIST, userId, ExportXhsHistoryRebateInfoRecordVo.class, ExportSourceTypeEnum.RED));
    }

}
