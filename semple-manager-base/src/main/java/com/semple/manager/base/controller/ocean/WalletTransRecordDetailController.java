package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportWalletTransRecordDetailVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.WalletTransRecordDetailExportServicesImpl;
import com.semple.manager.base.service.ocean.WalletTransRecordDetailService;
import com.semple.manager.base.vo.req.WalletTransRecordExportReqVo;
import com.semple.manager.base.vo.resp.WalletTransRecordDetailRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author feilong
 * @date 2025年03月11日 15:11
 * @description
 */
@RestController
@RequestMapping("/wallet/transRecordDetail")
public class WalletTransRecordDetailController {
    @Autowired
    private WalletTransRecordDetailService walletTransRecordDetailService;
    @Autowired
    private WalletTransRecordDetailExportServicesImpl walletTransRecordDetailExportService;

    @GetMapping("/find/list")
    public Result<List<WalletTransRecordDetailRespVo>> findList(@RequestParam(value = "tranId")String tranId) {
       return Result.success(walletTransRecordDetailService.findList(tranId));
    }

    @PostMapping("/exportData")
    @PreAuthorize(prems = "walletTrans:detail:export")
    public Result<Boolean> exportExcel(@RequestBody WalletTransRecordExportReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(walletTransRecordDetailExportService.executeExport(reqVo, ExportTypeEnum.WALLET_TRANS_RECORD_DETAIL_LIST, userId, ExportWalletTransRecordDetailVo.class, ExportSourceTypeEnum.OCEAN));
    }
}
