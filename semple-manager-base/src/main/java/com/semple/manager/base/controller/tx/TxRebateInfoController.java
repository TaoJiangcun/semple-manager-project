package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportTxRebateInfoVo;
import com.semple.manager.base.bean.vo.ExportWalletRebateInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.tx.TxRebateInfoExportServiceImpl;
import com.semple.manager.base.service.tx.TxRebateInfoService;
import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import com.semple.manager.base.vo.req.tx.TxRebateInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.QueryTxRebateInfoRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年08月14日 18:22
 * @description
 */
@RestController
@RequestMapping("/tx/rebateInfo")
public class TxRebateInfoController {
    @Autowired
    private TxRebateInfoService txRebateInfoService;

    @Autowired
    private TxRebateInfoExportServiceImpl txRebateInfoExportService;

    /**
     * @param id
     * @return * @return {@link Result <Boolean> }
     * @author feilong
     * @description //删除返点信息
     * @date 2024/7/3 下午3:47
     **/
    @PostMapping("/{id}")
    @PreAuthorize(prems = "tx:rebateInfo:delete")
    public Result<Boolean> delete(@PathVariable("id") Long id, @RequestHeader("userId") String userId) {
        return Result.success(txRebateInfoService.delete(id, userId));
    }
    @PostMapping("/updateEffectiveStatusById")
    public Result<Boolean> updateEffectiveStatusById(@RequestParam("id") Long id) {
        return Result.success(txRebateInfoService.updateEffectiveStatusById(id));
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
    @PreAuthorize(prems = "tx:rebateInfo:find")
    public Result<Page<QueryTxRebateInfoRespVo>> find(
            @RequestHeader Long corporateId,
            @RequestBody @Valid TxRebateInfoReqVo reqVo
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success(txRebateInfoService.findPage(reqVo));
    }


    @PostMapping("/exportData")
    @PreAuthorize(prems = "tx:rebate:exportData")
    public Result<Boolean> exportData(
            @RequestBody @Valid XhsRebateInfoReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success(txRebateInfoExportService.executeExport(reqVo, ExportTypeEnum.TX_REBATE_INFO_LIST, userId, ExportTxRebateInfoVo.class, ExportSourceTypeEnum.TX));
    }

    @GetMapping("/find/findGroupByEffectiveStatusCount")
    @PreAuthorize(prems = "tx:rebateInfo:find")
    public Result<List<QueryRebateEffectiveStatusCountRespVo>> findGroupByEffectiveStatusCount(@RequestHeader Long corporateId, @RequestParam(value = "custId", required = false) String custId, @RequestParam(value = "rePointId", required = false) String rePointId) {
        return Result.success(txRebateInfoService.findGroupByEffectiveStatusCount(corporateId,custId,rePointId));
    }

    @GetMapping("/findUpdateRebate")
    @PreAuthorize(prems = "tx:rebateInfo:find")
    public Result<List<QueryTxRebateInfoRespVo>> findUpdateRebate(
            @RequestHeader Long corporateId,
            @RequestParam(value = "agentId", required = false) Long agentId,
            @RequestParam(value = "industryClassId", required = false) Long industryClassId,
            @RequestParam(value = "id", required = false) String id,
            @RequestParam(value = "custId",required = false) String custId) {
        return Result.success(txRebateInfoService.findUpdateRebate(corporateId, agentId,  industryClassId, id, custId));
    }

    /***
     * 通过广告账户id 获取返点
     * @author aofaming
     * @date 2024/8/23 15:39
     * @param queryRebateInfoReqVo
     * @return Result<GetRebateInfoRespVo>
     */
    @PostMapping("/getRebateInfo")
    public Result<Map<String, QueryTxRebateInfoRespVo>> getRebateInfo(@RequestBody List<QueryRebateInfoReqVo> queryRebateInfoList) {
        return Result.success(txRebateInfoService.queryRebateInfo(queryRebateInfoList));
    }
}
