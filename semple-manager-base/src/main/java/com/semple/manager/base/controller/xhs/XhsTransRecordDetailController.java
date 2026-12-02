package com.semple.manager.base.controller.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportTransDetailVo;
import com.semple.manager.base.bean.vo.ExportXhsTransDetailVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.xhs.XhsTransRecordDetailExportServiceImpl;
import com.semple.manager.base.service.xhs.XhsTransRecordDetailService;
import com.semple.manager.base.vo.req.AddTransRecordDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransDetailReqVo;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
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
 * @date 2025/3/20 10:49
 */
@RestController
@RequestMapping("/xhs/trans/detail/")
@Slf4j
public class XhsTransRecordDetailController {

    @Autowired
    private XhsTransRecordDetailService xhsTransRecordDetailService;

    @Autowired
    private XhsTransRecordDetailExportServiceImpl xhsTransRecordDetailExportService;


    /**
     * 批量添加转账交易详细信息
     * @param list
     * @return
     */
    @PostMapping("batchInsert")
    public Result batchInsert(@RequestBody List<AddTransRecordDetailReqVo> list) {
        xhsTransRecordDetailService.batchInser(list);
        return Result.success();
    }


    /**
     * 分页
     * @param reqVo
     * @return
     */
    @PostMapping("queryList")
    @PreAuthorize(prems = "xhs:trans:detail:queryList")
    public Result<Page<QueryTransDetailRespVo>> queryList(@RequestBody @Valid QueryTransDetailReqVo reqVo, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(xhsTransRecordDetailService.queryList(reqVo));
    }

    @PostMapping("exportData")
    @PreAuthorize(prems = "xhs:trans:detail:exportData")
    public Result<Boolean> exportData(@RequestBody SupplementPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(xhsTransRecordDetailExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_DETAIL_LIST, userId, ExportXhsTransDetailVo.class, ExportSourceTypeEnum.RED));
    }


//    /**
//     * 导出数据
//     * @param reqVo
//     * @param userId
//     * @return
//     */
//    @PostMapping("exportData")
//    @SelectionScope(prems = "trans:detail:queryList")
//    public Result<Boolean> exportData(@RequestBody QueryTransDetailReqVo reqVo, @RequestHeader String userId) {
//        return Result.success(transRecordDetailExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_DETAIL_LIST, userId, ExportTransDetailVo.class));
//    }


    /**
     * 获取交易记录对应返点记录
     * @param id
     * @return
     */
    @GetMapping("getRebate/{id}")
    public Result<List<GetTransRecordRebateRespVo>> getRebate(@PathVariable("id") String id) {
        return Result.success(xhsTransRecordDetailService.getRebate(id));
    }
}
