package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportTxWalletAcctInfoRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.tx.TxWalletAcctInfoExportServiceImpl;
import com.semple.manager.base.service.tx.TxWalletAcctInfoService;
import com.semple.manager.base.vo.req.GetWalletInfosReqVo;
import com.semple.manager.base.vo.req.tx.TxWalletAcctInfoPageReqVo;
import com.semple.manager.base.vo.resp.GetWalletInfoRespVo;
import com.semple.manager.base.vo.resp.tx.QueryTxWalletAcctInfoRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/tx/wallet/info/")
@Slf4j
public class TxWalletAcctInfoController {


    @Autowired
    private TxWalletAcctInfoService txWalletAcctInfoService;

    @Autowired
    private TxWalletAcctInfoExportServiceImpl txWalletAcctInfoExportService;


    /***
     * 根据钱包id数组查询钱包信息
     * @param walletId
     * @return
     */
    @PostMapping("queryByWalletIds")
    public Result<Map<String, GetWalletInfoRespVo>> queryByWalletIds(@RequestBody GetWalletInfosReqVo reqVo) {
        return Result.success(txWalletAcctInfoService.queryByWalletIds(reqVo.getWalletIds()));
    }

    @GetMapping("findPage")
    @PreAuthorize(prems = "tx:walletInfo:findPage")
    public Result<Page<QueryTxWalletAcctInfoRespVo>> findPage(@RequestParam(required = false, defaultValue = "1") Integer pageIndex,
                                                              @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                                                              @RequestParam(required = false) Long associatedWalletId) {

        return Result.success(txWalletAcctInfoService.findPage(Collections.singletonList(associatedWalletId),null, pageIndex, pageSize));
    }

    @PostMapping("export")
    @PreAuthorize(prems = "tx:walletInfo:export")
    public Result<Boolean> export(@RequestBody TxWalletAcctInfoPageReqVo reqVo,@RequestHeader String userId, @RequestHeader Long corporateId){
        reqVo.setCorporateId(corporateId);
        return Result.success(txWalletAcctInfoExportService.executeExport(reqVo, ExportTypeEnum.TX_WALLET_ACCOUNT_LIST, userId, ExportTxWalletAcctInfoRecordVo.class, ExportSourceTypeEnum.TX));
    }
}
