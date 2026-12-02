package com.semple.manager.base.controller.tx;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportWalletTransRecordDetailVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.tx.TxWalletTransRecordDetailExportServicesImpl;
import com.semple.manager.base.service.tx.TxWalletTransRecordDetailService;
import com.semple.manager.base.vo.req.WalletTransRecordExportReqVo;
import com.semple.manager.base.vo.resp.WalletTransRecordDetailRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月11日 15:11
 * @description
 */
@RestController
@RequestMapping("/tx/wallet/transRecordDetail")
public class TxWalletTransRecordDetailController {

    @Autowired
    private TxWalletTransRecordDetailService txWalletTransRecordDetailService;
    @Autowired
    private TxWalletTransRecordDetailExportServicesImpl txWalletTransRecordDetailExportServices;

    @GetMapping("/find/list")
    public Result<List<WalletTransRecordDetailRespVo>> findList(@RequestParam(value = "tranId")String tranId) {
        return Result.success(txWalletTransRecordDetailService.findList(tranId));
    }

    @PostMapping("/exportData")
    @PreAuthorize(prems = "tx:walletTrans:detail:export")
    public Result<Boolean> exportExcel(@RequestBody WalletTransRecordExportReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(txWalletTransRecordDetailExportServices.executeExport(reqVo, ExportTypeEnum.WALLET_TRANS_RECORD_DETAIL_LIST, userId, ExportWalletTransRecordDetailVo.class, ExportSourceTypeEnum.OCEAN));
    }
    
}
