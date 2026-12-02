package com.semple.manager.base.controller.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.xhs.vo.ExportXhsRebateSecondInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.export.service.xhs.XhsRebateSecondInfoExportServiceImpl;
import com.semple.manager.base.service.xhs.XhsRebateSecondInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.xhs.XhsRebateSecondInfoReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsRebateSecondInfoRespVo;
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
@RequestMapping("/xhs/rebateSecondInfo")
public class XhsRebateSecondInfoController {
    @Autowired
    private XhsRebateSecondInfoService xhsRebateSecondInfoService;

    @Autowired
    private XhsRebateSecondInfoExportServiceImpl xhsRebateSecondInfoExportService;

    @DeleteMapping("/{id}")
    @PreAuthorize(prems = "rebateSecondInfo:delete")
    public Result<String> delete(@PathVariable("id") Long id, @RequestHeader("userId") String userId) {
        if (!xhsRebateSecondInfoService.delete(id, userId)) {
            throw new BaseServiceException(ExceptionEnum.DELETE_ERROR);
        }
        return Result.success("删除成功");
    }

    @PostMapping("/updateEffectiveStatusById")
    public Result<String> updateEffectiveStatusById(@RequestParam("id") Long id) {
        if (!xhsRebateSecondInfoService.updateEffectiveStatusById(id)) {
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("更新成功");
    }

    @PostMapping("/find/page")
    @PreAuthorize(prems = "rebateSecondInfo:find")
    public Result<Page<QueryXhsRebateSecondInfoRespVo>> find(
            @RequestHeader Long corporateId,
            @RequestBody @Valid XhsRebateSecondInfoReqVo reqVo
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success( xhsRebateSecondInfoService.findPage(reqVo));
    }

    @PostMapping("/exportData")
    @PreAuthorize(prems = "rebateSecondInfo:exportData")
    public Result<Boolean> exportData(
            @RequestBody @Valid XhsRebateSecondInfoReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success(xhsRebateSecondInfoExportService.executeExport(reqVo, ExportTypeEnum.XHS_REBATE_SECOND_INFO_LIST, userId, ExportXhsRebateSecondInfoVo.class, ExportSourceTypeEnum.RED));
    }

    @GetMapping("/find/list")
    public Result<List<QueryXhsRebateSecondInfoRespVo>> findList(@RequestHeader Long corporateId,
                                                           @RequestParam(value = "agentId", required = false) Long agentId,
                                                           @RequestParam(value = "subAdvertiserIds", required = false) String subAdvertiserIds) {
        return Result.success(xhsRebateSecondInfoService.findList(corporateId, agentId, subAdvertiserIds));
    }

    @GetMapping("/find/findGroupByEffectiveStatusCount")
    public Result<List<QueryRebateEffectiveStatusCountRespVo>> findGroupByEffectiveStatusCount(@RequestHeader Long corporateId,
                                                                                               @RequestParam(value = "agentId", required = false) Long agentId,
                                                                                               @RequestParam(value = "rePointId", required = false) String rePointId) {
        return Result.success(xhsRebateSecondInfoService.findGroupByEffectiveStatusCount(corporateId,agentId,rePointId));
    }

    /**
     * 根据广告账户id列表查询
     * @param agentId
     * @param advertiserAcctInfoIds
     * @return
     */
    @GetMapping("/find/queryBySubAdvertiserIds")
    public Result<List<QueryXhsRebateSecondInfoRespVo>> queryBySubAdvertiserIds(@RequestParam(required = false) Long agentId,
                                                                          @RequestParam(required = false) String advertiserAcctInfoIds) {
        return Result.success(xhsRebateSecondInfoService.queryBySubAdvertiserIds(agentId, advertiserAcctInfoIds));
    }

}
