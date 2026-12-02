package com.semple.manager.base.controller.ocean;

import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportTransDetailVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.TransRecordDetailExportServiceImpl;
import com.semple.manager.base.service.ocean.TransRecordDetailService;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.resp.GetTransRecordRebateRespVo;
import com.semple.manager.base.vo.resp.QueryTransDetailRespVo;
import com.semple.manager.utils.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @ClassName TransferTotalController
 * @Description 交易详细记录
 * @Author aofaming
 * @Date 2024/5/14 17:10
 * @Version 1.0
 */
@RestController
@RequestMapping("/trans/detail/")
@Slf4j
public class TransRecordDetailController {

    @Autowired
    private TransRecordDetailService transRecordDetailService;

    @Autowired
    private TransRecordDetailExportServiceImpl transRecordDetailExportService;



    /***
     * 批量添加转账交易详细信息
     * @author aofaming
     * @date 2024/8/27 10:40
       * @param list 
       * @return Result 
     */
    @PostMapping("batchInsert")
    public Result batchInsert(@RequestBody List<AddTransRecordDetailReqVo> list) {
        transRecordDetailService.batchInser(list);
        return Result.success();
    }

    @GetMapping("queryList")
    @PreAuthorize(prems = "trans:queryList")
    public Result<List<QueryTransDetailRespVo>> queryList(@RequestParam(value = "tranId")String tranId){
        return Result.success(transRecordDetailService.queryList(tranId));
    }

    @PostMapping("exportData")
    @PreAuthorize(prems = "trans:detail:exportData")
    public Result<Boolean> exportData(@RequestBody QueryTransRecordListReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(transRecordDetailExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_DETAIL_LIST, userId, ExportTransDetailVo.class, ExportSourceTypeEnum.OCEAN));
    }


    @GetMapping("getRebate/{id}")
    public Result<List<GetTransRecordRebateRespVo>> getRebate(@PathVariable("id") String id){
        return Result.success(transRecordDetailService.getRebate(id));
    }
}
