package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportTxHistoryRebateInfoRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.tx.TxHistoryRebateInfoExportServiceImpl;
import com.semple.manager.base.service.tx.TxAdvertiserAcctRebateInfoService;
import com.semple.manager.base.vo.req.QueryTxHistoryRebateInfoExportReqVo;
import com.semple.manager.base.vo.resp.QueryTxHistoryRebateInfoRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * @author feilong
 * @date 2025年08月21日 9:17
 * @description
 */
@RestController
@RequestMapping("/tx/advertiserAcctRebateInfo")
public class TxAdvertiserAcctRebateInfoController {
    @Autowired
    private TxAdvertiserAcctRebateInfoService txAdvertiserAcctRebateInfoService;

    @Autowired
    private TxHistoryRebateInfoExportServiceImpl historyRebateInfoExportService;
    @GetMapping("/queryHistoryRebateInfo")
    @PreAuthorize(prems = "tx:rebateInfo:queryHistoryRebateInfo")
    public Result<Page<QueryTxHistoryRebateInfoRespVo>> queryHistoryRebateInfo(@RequestHeader Long corporateId,
                                                                               @RequestParam(value = "advertiserId", required = false) Long advertiserId,
                                                                               @RequestParam(value = "startTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd")Date startTime,
                                                                               @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd")Date endTime,
                                                                               @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                               @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(txAdvertiserAcctRebateInfoService.queryHistoryRebateInfo(corporateId, advertiserId, startTime, endTime, pageIndex, pageSize));
    }

    @GetMapping("/export/queryHistoryRebateInfo")
    @PreAuthorize(prems = "tx:rebateInfo:queryHistoryRebateInfo")
    public Result<Boolean> exportCustInfoRecord(@RequestHeader Long corporateId, @RequestHeader String userId, QueryTxHistoryRebateInfoExportReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(historyRebateInfoExportService.executeExport(reqVo, ExportTypeEnum.HISTORY_REBATE_INFO_LIST, userId, ExportTxHistoryRebateInfoRecordVo.class, ExportSourceTypeEnum.TX));
    }
}
