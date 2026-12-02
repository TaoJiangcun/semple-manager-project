package com.semple.manager.base.controller.ocean;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportRebateSecondInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.export.service.ocean.RebateSecondInfoExportServiceImpl;
import com.semple.manager.base.service.ocean.RebateSecondInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.QueryRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.GetAgentRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetAgentRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;
import com.semple.manager.base.vo.resp.RebateSecondInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.websocket.server.PathParam;
import java.math.BigDecimal;
import java.util.List;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/rebateInfo/second/")
public class RebateSecondInfoController {



    @Autowired
    private RebateSecondInfoService rebateSecondInfoService;

    @Autowired
    private RebateSecondInfoExportServiceImpl rebateSecondInfoExportService;



    /**
     * @param id
     * @return * @return {@link Result<String> }
     * @author feilong
     * @description //删除返点信息
     * @date 2024/7/3 下午3:47
     **/
    @DeleteMapping("/{id}")
    @PreAuthorize(prems = "rebateSecondInfo:delete")
    public Result<String> delete(@PathVariable("id") Long id, @RequestHeader("userId") String userId) {
        if (!rebateSecondInfoService.delete(id, userId)) {
            throw new BaseServiceException(ExceptionEnum.DELETE_ERROR);
        }
        return Result.success("删除成功");
    }

    @PostMapping("/updateEffectiveStatusById")
    public Result<String> updateEffectiveStatusById(@RequestParam("id") Long id) {
        if (!rebateSecondInfoService.updateEffectiveStatusById(id)) {
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("更新成功");
    }

    /**
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Result<List< RebateInfoRespVo >> }
     * @author feilong
     * @description //分页查询所有返点信息
     * @date 2024/7/4 下午2:30
     **/
    @GetMapping("/findPage")
    @PreAuthorize(prems = "rebateSecondInfo:find")
    public Result<Page<RebateSecondInfoRespVo>> find(
            @RequestHeader Long corporateId,
            @RequestParam(value = "agentId", required = false) Long agentId,
            @RequestParam(value = "id", required = false) String id,
            @RequestParam(value = "effectiveStatus", required = false) String effectiveStatus,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize
    ) {
        return Result.success(rebateSecondInfoService.findAll(pageIndex, pageSize, corporateId, agentId,  id, effectiveStatus));
    }


    /**
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Result<List<RebateInfoRespVo>> }
     * @author feilong
     * @description //分页查询所有返点信息
     * @date 2024/7/4 下午2:30
     **/
    @PostMapping("/exportData")
    @PreAuthorize(prems = "rebateSecondInfo:exportData")
    public Result<Boolean> exportData(
            @RequestBody @Valid QueryRebateSecondInfoReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success(rebateSecondInfoExportService.executeExport(reqVo, ExportTypeEnum.REBATE_SECOND_INFO_LIST, userId, ExportRebateSecondInfoVo.class, ExportSourceTypeEnum.OCEAN));
    }

    @GetMapping("/find/findGroupByEffectiveStatusCount")
    @PreAuthorize(prems = "rebateSecondInfo:find")
    public Result<List<QueryRebateEffectiveStatusCountRespVo>> findGroupByEffectiveStatusCount(@RequestHeader Long corporateId, @PathParam("agentId") Long agentId, @PathParam("id") Long id) {
        return Result.success(rebateSecondInfoService.findGroupByEffectiveStatusCount(corporateId,agentId,id));
    }

    @GetMapping("/findUpdateRebate")
    @PreAuthorize(prems = "rebateSecondInfo:find")
    public Result<List<RebateSecondInfoRespVo>> findUpdateRebate(
            @RequestHeader Long corporateId,
            @RequestParam(value = "agentId", required = false) Long agentId, @RequestParam(value = "acctTypeId", required = false) Long acctTypeId, @RequestParam(value = "acctTypeRuleId", required = false) Long acctTypeRuleId,
            @RequestParam(value = "industryClassId", required = false) Long industryClassId, @RequestParam(value = "systemTagId", required = false) Long systemTagId,
            @RequestParam(value = "publicPolicy", required = false) BigDecimal publicPolicy, @RequestParam(value = "publicPolicyWhere", required = false) String publicPolicyWhere,
            @RequestParam(value = "privatePolicy", required = false) BigDecimal privatePolicy, @RequestParam(value = "privatePolicyWhere", required = false) String privatePolicyWhere,
            @RequestParam(value = "id", required = false) String id) {
        return Result.success(rebateSecondInfoService.findUpdateRebate(corporateId, agentId, acctTypeId, acctTypeRuleId, industryClassId, systemTagId, publicPolicy, publicPolicyWhere, privatePolicy, privatePolicyWhere, id));
    }



}
