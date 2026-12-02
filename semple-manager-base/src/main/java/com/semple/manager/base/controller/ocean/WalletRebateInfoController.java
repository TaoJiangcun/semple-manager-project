package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.ocean.WalletRebateInfo;
import com.semple.manager.base.bean.vo.ExportWalletRebateInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.export.service.ocean.WalletRebateInfoExportServiceImpl;
import com.semple.manager.base.service.ocean.WalletRebateInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.QueryWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.UpdateWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.WalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetWalletRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;
import com.semple.manager.base.vo.resp.WalletRebateInfoRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/wallet/rebate/")
@Slf4j
public class WalletRebateInfoController {


    @Autowired
    private WalletRebateInfoService walletRebateInfoService;


    @Autowired
    private WalletRebateInfoExportServiceImpl walletRebateInfoExportService;

    @PostMapping("add")
    public Result<WalletRebateInfo> add(@RequestBody AddWalletRebateInfoReqVo addWalletRebateInfoReqVo){
        return Result.success(walletRebateInfoService.insert(addWalletRebateInfoReqVo));
    }

    @PostMapping("update")
    public Result<Long> update(@RequestBody UpdateWalletRebateInfoReqVo updateWalletRebateInfoReqVo){
        return Result.success(walletRebateInfoService.update(updateWalletRebateInfoReqVo));
    }

    @PostMapping("updateEffectiveStatusById")
    public Result<String> updateEffectiveStatusById(@RequestParam("id") Long id) {
        if (!walletRebateInfoService.updateEffectiveStatusById(id)) {
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("更新成功");
    }

    @GetMapping("find/findGroupByEffectiveStatusCount")
    @PreAuthorize(prems = "walletRebate:page")
    public Result<List<QueryRebateEffectiveStatusCountRespVo>> findGroupByEffectiveStatusCount(@RequestHeader Long corporateId,
                                                                                               @RequestParam(value = "custId", required = false) Long custId,
                                                                                               @RequestParam(value ="rePointId", required = false) String rePointId) {
        return Result.success(walletRebateInfoService.findGroupByEffectiveStatusCount(corporateId,custId,rePointId));
    }

    @GetMapping("/findUpdateRebate")
    @PreAuthorize(prems = "walletRebate:page")
    public Result<List<WalletRebateInfoRespVo>> findUpdateRebate(
            @RequestHeader Long corporateId,
            @RequestParam(value = "agentId", required = false) Long agentId,
            @RequestParam(value = "walletName", required = false) String walletName,
            @RequestParam(value = "id", required = false) String id,
            @RequestParam(value = "custId", required = false) String custId) {
        return Result.success(walletRebateInfoService.findUpdateRebate(corporateId, agentId, walletName, id, custId));
    }

    @PostMapping("find/page")
    @PreAuthorize(prems = "walletRebate:page")
    public Result<Page<WalletRebateInfoRespVo>> findWalletRebateInfoPage(@RequestHeader Long corporateId, @RequestBody @Valid WalletRebateInfoReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(walletRebateInfoService.findPage(reqVo));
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
    @PreAuthorize(prems = "walletRebate:exportData")
    public Result<Boolean> exportData(
            @RequestBody @Valid WalletRebateInfoReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success(walletRebateInfoExportService.executeExport(reqVo, ExportTypeEnum.WALLET_REBATE_INFO_LIST, userId, ExportWalletRebateInfoVo.class, ExportSourceTypeEnum.OCEAN));
    }

    /***
     * 根据条件获取返点信息
     * @param list
     * @return
     */
    @PostMapping("queryRebateInfo")
    public Result<Map<String, GetWalletRebateInfoRespVo>> queryRebateInfo(@RequestBody QueryWalletRebateInfoReqVo reqVo){
        return Result.success(walletRebateInfoService.queryRebateInfo(reqVo));
    }

    @DeleteMapping("delete/{id}")
    @PreAuthorize(prems = "walletRebate:deleted")
    public Result<Boolean> delete(@PathVariable("id") Long id, @RequestHeader("userId") String userId){
        return Result.success(walletRebateInfoService.delete(id,userId));
    }
}
