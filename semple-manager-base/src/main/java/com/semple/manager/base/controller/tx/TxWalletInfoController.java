package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.service.tx.TxWalletInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.WalletAcctInfoBindCustReqVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author feilong
 * @date 2025年11月05日 11:52
 * @description
 */
@RestController
@RequestMapping("/tx/walletInfo")
public class TxWalletInfoController {
    @Autowired
    private TxWalletInfoService txWalletInfoService;
    @Autowired
    private RedisUtils redisUtils;
    @GetMapping("/syncTxWalletAcctInfo")
    @PreAuthorize(prems = "tx:walletInfo:sync")
    public Result<String> syncTxWalletAcctInfo(@RequestHeader Long corporateId) {
        if (redisUtils.exists(String.format(RedisKeyConstant.TxWalletSync, corporateId))) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "二次同步需间隔20分钟");
        }
        txWalletInfoService.syncTxWalletAcctInfo(corporateId);
        return Result.success();
    }

    @GetMapping("/find/syncTime")
    public Result<String> findSyncTime(@RequestHeader("corporateId") Long corporateId) {
        return Result.success(txWalletInfoService.findSyncTime(corporateId));
    }

    @PostMapping("/bindCust")
    @PreAuthorize(prems = "tx:walletInfo:bindCust")
    public Result<Boolean> bindCust(@RequestBody WalletAcctInfoBindCustReqVo walletAcctInfoBindCustReqVo) {
        return Result.success(txWalletInfoService.bindCust(walletAcctInfoBindCustReqVo));
    }

    @GetMapping("/findPage")
    @PreAuthorize(prems = "tx:walletInfo:page")
    public Result<Page<QueryTxWalletInfoRespVo>> findPage(@RequestHeader Long corporateId,
                                                          @RequestParam(required = false, defaultValue = "1") Integer pageIndex,
                                                          @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                                                          @RequestParam(required = false) String custId,
                                                          @RequestParam(required = false) String walletName){
        return Result.success(txWalletInfoService.findPage(pageIndex, pageSize, corporateId, custId, walletName));
    }
    @GetMapping("find/listByCustId")
    public Result<List<QueryTxWalletInfoRespVo>> findListByCustId(@RequestParam(value = "custId") String custId, @RequestParam(required = false) Long agentId) {
        return Result.success(txWalletInfoService.findListByCustId(custId, agentId));
    }
}
