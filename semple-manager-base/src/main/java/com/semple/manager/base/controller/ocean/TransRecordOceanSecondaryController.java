package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportSecondaryOrderByOceanDetailRecordVo;
import com.semple.manager.base.bean.vo.ExportSecondaryOrderByOceanRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.TransRecordOceanDetailSecondaryExportServiceImpl;
import com.semple.manager.base.export.service.ocean.TransRecordOceanSecondaryExportServiceImpl;
import com.semple.manager.base.service.ocean.TransRecordOceanSecondaryService;
import com.semple.manager.base.vo.req.SupplementOceanPageReqVo;
import com.semple.manager.base.vo.req.xhs.QueryXhsTransferInfoReqVo;
import com.semple.manager.base.vo.req.xhs.XhsTransactionDetailsReqVo;
import com.semple.manager.base.vo.resp.EnterOrderTransactionDetailsRespVo;
import com.semple.manager.base.vo.resp.EnterOrderTransferRecordRespVo;
import com.semple.manager.base.vo.resp.xhs.EnterXhsOrderTransferRecordRespVo;
import com.semple.manager.utils.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/10/29 14:35
 * @description: 巨量二代订单
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/secondRecord/ocean")
public class TransRecordOceanSecondaryController {

    private final TransRecordOceanSecondaryExportServiceImpl transRecordOceanSecondaryExportService;

    private final TransRecordOceanDetailSecondaryExportServiceImpl transRecordOceanDetailSecondaryExportService;

    private final TransRecordOceanSecondaryService transRecordOceanSecondaryService;


    /**
     * 补录订单——查询转账记录
     */
    @PostMapping("/queryTransferInfo")
    @PreAuthorize(prems = "record:second:saveByOcean")
    public Result<EnterOrderTransferRecordRespVo> queryTransferInfo(@Valid @RequestBody QueryXhsTransferInfoReqVo reqVo, @RequestHeader String userId,@RequestHeader Long corporateId) {
        reqVo.setUserId(userId);
        return Result.success(transRecordOceanSecondaryService.queryTransferInfo(reqVo, false,corporateId));
    }


    /**
     * 手动补单——退款|转账场景 根据录入交易信息 返回交易明细
     * @return
     */
    @PostMapping("/findFillInfo")
    @PreAuthorize(prems = "record:second:saveByOcean")
    public Result<List<EnterOrderTransactionDetailsRespVo>> findFillInfo(@RequestBody XhsTransactionDetailsReqVo transactionDetailsReqVo,@RequestHeader Long corporateId) {
        return Result.success(transRecordOceanSecondaryService.findFillInfo(transactionDetailsReqVo,corporateId));
    }


    /**
     * 手动补单提交
     * @param reqVo
     */
    @PostMapping("/saveTransRecord")
    @PreAuthorize(prems = "record:second:saveByOcean")
    public Result<Boolean> saveTransRecord(@Valid @RequestBody QueryXhsTransferInfoReqVo reqVo,@RequestHeader String userId,@RequestHeader Long corporateId) {
        reqVo.setUserId(userId);
        if (reqVo.getChangeFundAccount() == null) {
            return Result.error("资金选项不能为空");
        }
        return Result.success(transRecordOceanSecondaryService.saveTransRecord(reqVo, false,corporateId));
    }


    /**
     * 补录订单分页
     * @return
     */
    @PostMapping("/supplementPage")
    @PreAuthorize(prems = "record:second:pageByOcean")
    public Result<Page<EnterXhsOrderTransferRecordRespVo>> supplementPage(@RequestBody SupplementOceanPageReqVo param, @RequestHeader Long corporateId) {
        param.setCorporateId(corporateId);
        return Result.success(transRecordOceanSecondaryService.supplementPage(param));
    }


    /**
     * 导入订单信息
     * @param userId
     * @param corporateId
     * @param fileUrl
     */
    @GetMapping("/importExcel")
    @PreAuthorize(prems = "record:second:importByOcean")
    public Result<String> importExcel(@RequestHeader String userId,
                                      @RequestHeader Long corporateId,
                                      @RequestParam String fileUrl) {
        transRecordOceanSecondaryService.importExcel(userId, corporateId, fileUrl);
        return Result.success();
    }


    /**
     * 删除补录订单
     * @return
     */
    @DeleteMapping("/remove/{id}")
    @PreAuthorize(prems = "record:second:removeSupplementOrderByOcean")
    public Result<Boolean> removeSupplementOrder(@PathVariable String id) {
        return Result.success(transRecordOceanSecondaryService.removeSupplementOrder(id));
    }


    /**
     * 导出交易记录
     * @param reqVo
     * @param userId
     * @return
     */
    @PostMapping("/export")
    @PreAuthorize(prems = "record:second:exportByOcean")
    public Result<Boolean> exportData(@RequestBody SupplementOceanPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(transRecordOceanSecondaryExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_SECONDARY_OCEAN, userId, ExportSecondaryOrderByOceanRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }


    /**
     * 导出交易明细
     * @param reqVo
     * @param userId
     * @param corporateId
     * @return
     */
    @PostMapping("/exportDetail")
    @PreAuthorize(prems = "record:second:exportByOceanDetail")
    public Result<Boolean> exportDetail(@RequestBody SupplementOceanPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(transRecordOceanDetailSecondaryExportService.executeExport(reqVo, ExportTypeEnum.TRANS_RECORD_SECONDARY_DETAIL, userId, ExportSecondaryOrderByOceanDetailRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }


}
