package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportTxTransDetailVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.tx.TxTransRecordDetailExportServiceImpl;
import com.semple.manager.base.service.tx.TxTransRecordDetailService;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransDetailReqVo;
import com.semple.manager.base.vo.req.xhs.SupplementPageReqVo;
import com.semple.manager.base.vo.resp.GetTransRecordRebateRespVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 交易详细记录 控制器
 * @author zengzhewen
 * @date 2025/8/12 09:39
 */
@RestController
@RequestMapping("/tx/trans/detail/")
@Slf4j
public class TxTransRecordDetailController {

    @Autowired
    private TxTransRecordDetailService txTransRecordDetailService;

    @Autowired
    private TxTransRecordDetailExportServiceImpl txTransRecordDetailExportService;

    /**
     * 批量添加转账交易详细信息
     * @param list
     * @return
     */
    @PostMapping("batchInsert")
    public Result batchInsert(@RequestBody List<AddTransRecordDetailReqVo> list) {
        txTransRecordDetailService.batchInser(list);
        return Result.success();
    }

    /**
     * 分页
     * @param reqVo
     * @return
     */
    @Deprecated
    @PostMapping("queryList")
    @PreAuthorize(prems = "tx:trans:detail:queryList")
    public Result<Page<QueryTransDetailRespVo>> queryList(@RequestBody @Valid QueryTransDetailReqVo reqVo, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(txTransRecordDetailService.queryList(reqVo));
    }

    /**
     * 导出
     * @param reqVo
     * @param userId
     * @param corporateId
     * @return
     */
    @PostMapping("exportData")
    @PreAuthorize(prems = "tx:trans:detail:exportData")
    public Result<Boolean> exportData(@RequestBody SupplementPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(txTransRecordDetailExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_DETAIL_LIST, userId, ExportTxTransDetailVo.class, ExportSourceTypeEnum.TX));
    }


    /**
     * 获取交易记录对应返点记录
     * @param id
     * @return
     */
    @GetMapping("getRebate/{id}")
    public Result<List<GetTransRecordRebateRespVo>> getRebate(@PathVariable("id") String id) {
        return Result.success(txTransRecordDetailService.getRebate(id));
    }
}
