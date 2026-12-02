package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.tx.TxWalletRebateInfo;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.service.tx.TxWalletRebateInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.QueryWalletRebateInfoReqVo;
import com.semple.manager.base.vo.req.UpdateWalletRebateInfoReqVo;
import com.semple.manager.base.vo.resp.GetWalletRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.tx.TxWalletRebateInfoRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年11月05日 11:52
 * @description
 */
@RestController
@RequestMapping("/tx/wallet/rebate/")
@Slf4j
public class TxWalletRebateInfoController {


    @Autowired
    private TxWalletRebateInfoService txWalletRebateInfoService;


    @PostMapping("add")
    public Result<TxWalletRebateInfo> add(@RequestBody AddWalletRebateInfoReqVo addWalletRebateInfoReqVo){
        return Result.success(txWalletRebateInfoService.insert(addWalletRebateInfoReqVo));
    }

    @PostMapping("update")
    public Result<Long> update(@RequestBody UpdateWalletRebateInfoReqVo updateWalletRebateInfoReqVo) {
        return Result.success(txWalletRebateInfoService.update(updateWalletRebateInfoReqVo));

    }

    @DeleteMapping("delete/{id}")
    @PreAuthorize(prems = "tx:walletRebate:deleted")
    public Result<Boolean> delete(@PathVariable("id") Long id, @RequestHeader("userId") String userId){
        return Result.success(txWalletRebateInfoService.delete(id,userId));
    }


    @GetMapping("find/findGroupByEffectiveStatusCount")
    @PreAuthorize(prems = "tx:walletRebate:page")
    public Result<List<QueryRebateEffectiveStatusCountRespVo>> findGroupByEffectiveStatusCount(@RequestHeader Long corporateId,
                                                                                               @RequestParam(value = "custId", required = false) String custId,
                                                                                               @RequestParam(value ="rePointId", required = false) String rePointId) {
        return Result.success(txWalletRebateInfoService.findGroupByEffectiveStatusCount(corporateId,custId,rePointId));
    }

    @GetMapping("/findUpdateRebate")
    @PreAuthorize(prems = "tx:walletRebate:page")
    public Result<List<TxWalletRebateInfoRespVo>> findUpdateRebate(
            @RequestHeader Long corporateId,
            @RequestParam(value = "agentId", required = false) Long agentId,
            @RequestParam(value = "walletName", required = false) String walletName,
            @RequestParam(value = "id", required = false) String id,
            @RequestParam(value = "custId", required = false) String custId) {
        return Result.success(txWalletRebateInfoService.findUpdateRebate(corporateId, agentId, walletName, id, custId));
    }

    @GetMapping("find/page")
    @PreAuthorize(prems = "tx:walletRebate:page")
    public Result<Page<TxWalletRebateInfoRespVo>> findWalletRebateInfoPage(@RequestHeader Long corporateId, @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                         @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                         @RequestParam(value = "custId", required = false) String custId,
                                                                         @RequestParam(value = "effectiveStatus", required = false) String effectiveStatus,
                                                                         @RequestParam(value = "rePointId", required = false) String id) {
        return Result.success(txWalletRebateInfoService.findPage(corporateId, pageIndex, pageSize, custId, effectiveStatus, id));
    }




    /***
         * 根据条件获取返点信息
         * @param list
         * @return
         */
    @PostMapping("queryRebateInfo")
    public Result<Map<String, GetWalletRebateInfoRespVo>> queryRebateInfo(@RequestBody QueryWalletRebateInfoReqVo reqVo){
        return Result.success(txWalletRebateInfoService.queryRebateInfo(reqVo));
    }

    @GetMapping("updateEffectiveStatusById")
    public Result<String> updateEffectiveStatusById(@RequestParam("id") Long id) {
        if (!txWalletRebateInfoService.updateEffectiveStatusById(id)) {
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("更新成功");
    }
}
