package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportTxRebateSecondInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.tx.TxRebateSecondInfoExportServiceImpl;
import com.semple.manager.base.service.tx.TxRebateSecondInfoService;
import com.semple.manager.base.vo.req.QueryRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.tx.TxRebateSecondInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsRebateInfoReqVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateSecondInfoRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.websocket.server.PathParam;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年08月14日 18:22
 * @description
 */
@RestController
@RequestMapping("/tx/rebateSecondInfo")
public class TxRebateSecondInfoController {
    @Autowired
    private TxRebateSecondInfoService txRebateSecondInfoService;

    @Autowired
    private TxRebateSecondInfoExportServiceImpl txRebateSecondInfoExportService;

    /**
     * @param id
     * @return * @return {@link Result <Boolean> }
     * @author feilong
     * @description //删除返点信息
     * @date 2024/7/3 下午3:47
     **/
    @PostMapping("/deleted/{id}")
    @PreAuthorize(prems = "rebateSecondInfo:delete")
    public Result<Boolean> delete(@PathVariable("id") Long id, @RequestHeader("userId") String userId) {
        return Result.success(txRebateSecondInfoService.delete(id, userId));
    }
    @PostMapping("/updateEffectiveStatusById")
    public Result<Boolean> updateEffectiveStatusById(@RequestParam("id") Long id) {
        return Result.success(txRebateSecondInfoService.updateEffectiveStatusById(id));
    }

    /**
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Result< List < RebateInfoRespVo >> }
     * @author feilong
     * @description //分页查询所有返点信息
     * @date 2024/7/4 下午2:30
     **/
    @PostMapping("/find/page")
    @PreAuthorize(prems = "rebateSecondInfo:find")
    public Result<Page<QueryTxRebateSecondInfoRespVo>> find(
            @RequestHeader Long corporateId,
            @RequestBody @Valid TxRebateSecondInfoReqVo reqVo
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success(txRebateSecondInfoService.findPage(reqVo));
    }


    @PostMapping("/exportData")
    @PreAuthorize(prems = "rebateSecondInfo:exportData")
    public Result<Boolean> exportData(
            @RequestBody @Valid XhsRebateInfoReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success(txRebateSecondInfoExportService.executeExport(reqVo, ExportTypeEnum.TX_REBATE_SECOND_INFO_LIST, userId, ExportTxRebateSecondInfoVo.class, ExportSourceTypeEnum.TX));
    }

    @GetMapping("/find/findGroupByEffectiveStatusCount")
    @PreAuthorize(prems = "tx:rebateSecondInfo:find")
    public Result<List<QueryRebateEffectiveStatusCountRespVo>> findGroupByEffectiveStatusCount(@RequestHeader Long corporateId, @PathParam("agentId") Long agentId, @PathParam("rePointId") String rePointId) {
        return Result.success(txRebateSecondInfoService.findGroupByEffectiveStatusCount(corporateId,agentId,rePointId));
    }

    @GetMapping("/findUpdateRebate")
    @PreAuthorize(prems = "tx:rebateSecondInfo:find")
    public Result<List<QueryTxRebateSecondInfoRespVo>> findUpdateRebate(
            @RequestHeader Long corporateId,
            @RequestParam(value = "agentId", required = false) Long agentId,
            @RequestParam(value = "industryClassId", required = false) Long industryClassId,
            @RequestParam(value = "id", required = false) String id) {
        return Result.success(txRebateSecondInfoService.findUpdateRebate(corporateId, agentId,  industryClassId, id));
    }

    /***
     * 通过广告账户id 获取返点
     * @author aofaming
     * @date 2024/8/23 15:39
     * @param queryRebateSecondInfoReqVos
     * @return Result<GetRebateInfoRespVo>
     */
    @PostMapping("/getRebateInfo")
    public Result<Map<String, QueryTxRebateSecondInfoRespVo>> getRebateInfo(@RequestBody List<QueryRebateSecondInfoReqVo> queryRebateSecondInfoReqVos) {
        return Result.success(txRebateSecondInfoService.queryRebateInfo(queryRebateSecondInfoReqVos));
    }
}
