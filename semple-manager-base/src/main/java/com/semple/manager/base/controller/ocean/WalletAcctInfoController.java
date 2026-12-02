package com.semple.manager.base.controller.ocean;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.service.ocean.WalletAcctInfoService;
import com.semple.manager.base.vo.req.GetWalletInfosReqVo;
import com.semple.manager.base.vo.req.WalletAcctInfoBindCustReqVo;
import com.semple.manager.base.vo.resp.GetWalletInfoRespVo;
import com.semple.manager.base.vo.resp.WalletAcctInfoRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/wallet/info/")
@Slf4j
public class WalletAcctInfoController {


    @Autowired
    private WalletAcctInfoService walletAcctInfoService;


    /***
     * 根据钱包id数组查询钱包信息
     * @param walletId
     * @return
     */
    @PostMapping("queryByWalletIds")
    public Result<Map<String, GetWalletInfoRespVo>> queryByWalletIds(@RequestBody GetWalletInfosReqVo reqVo) {
        return Result.success(walletAcctInfoService.queryByWalletIds(reqVo.getWalletIds()));
    }

    @PostMapping("syncWalletInfo/{corporateId}")
    @PreAuthorize(prems = "walletInfo:sync")
    public Result<Boolean> syncWalletInfo(@RequestHeader("corporateId") Long corporateId) {
        return Result.success(walletAcctInfoService.syncWalletInfo(corporateId));
    }

    @GetMapping("find/syncTime")
    public Result<String> findSyncTime(@RequestHeader("corporateId") Long corporateId) {
        return Result.success(walletAcctInfoService.findSyncTime(corporateId));
    }
    
    @PostMapping("bindCust")
    @PreAuthorize(prems = "walletInfo:bindCust")
    public Result<Boolean> bindCust(@Valid @RequestBody WalletAcctInfoBindCustReqVo reqVo) {
        return Result.success(walletAcctInfoService.bindCust(reqVo));
    }

    @GetMapping("find/page")
    @PreAuthorize(prems = "walletInfo:page")
    public Result<Page<WalletAcctInfoRespVo>> findPage(
            @RequestHeader("corporateId") Long corporateId,
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(value = "walletName", required = false) String walletName,
            @RequestParam(value = "custId", required = false) String custId,
            @RequestParam(value = "acctTypeId", required = false) String acctTypeId,
            @RequestParam(value = "agentId", required = false) Long agentId
    ) {
        return Result.success(walletAcctInfoService.findPage(corporateId, pageIndex, pageSize, walletName, custId, acctTypeId, agentId));
    }

    @GetMapping("find/listByCustId")
    public Result<List<WalletAcctInfoRespVo>> findListByCustId(@RequestParam(value = "custId") String custId) {
        return Result.success(walletAcctInfoService.findListByCustId(custId));
    }
}
