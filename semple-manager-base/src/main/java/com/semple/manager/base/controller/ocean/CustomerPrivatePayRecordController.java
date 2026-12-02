package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportPrivatePayByClaimRecordVo;
import com.semple.manager.base.bean.vo.ExportPrivatePayRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.CustomerPrivatePayByClaimRecordExportServiceImpl;
import com.semple.manager.base.export.service.ocean.CustomerPrivatePayRecordExportServiceImpl;
import com.semple.manager.base.service.ocean.CustomerPrivatePayRecordService;
import com.semple.manager.base.vo.req.AddCustPrivatePayRecordReqVo;
import com.semple.manager.base.vo.req.BatchApprovePrivatePayRecordReqVo;
import com.semple.manager.base.vo.req.QueryCustPrivPayRecordReqVo;
import com.semple.manager.base.vo.resp.CustPriPayRecordPageRespVo;
import com.semple.manager.base.vo.resp.PrivatePayRecordStatisticsRespVo;
import com.semple.manager.base.vo.resp.QueryCustPriPayRecordRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;

/**
 * @ClassName CustomerPrivatePayRecordController
 * @Description 客户对私打款
 * @Author aofaming
 * @Date 2024/10/25 9:38
 * @Version 1.0
 */
@RestController
@RequestMapping("customer/private/payRecord/")
public class CustomerPrivatePayRecordController {

    @Autowired
    private CustomerPrivatePayRecordService customerPrivatePayRecordService;

    @Autowired
    private CustomerPrivatePayByClaimRecordExportServiceImpl privatePayByClaimRecordExportService;

    @Autowired
    private CustomerPrivatePayRecordExportServiceImpl customerPrivatePayRecordExportService;

    /**
     * 认领打款
     * @param addReqVo
     * @return
     */
    @PostMapping("add")
    @PreAuthorize(prems="customer:payRecord:updatePayRecord")
    public Result add(@RequestBody @Valid AddCustPrivatePayRecordReqVo addReqVo) {
        if (addReqVo.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("金额不合法");
        }
        return Result.success(customerPrivatePayRecordService.add(addReqVo));
    }

    /**
     * 认领打款-对私
     * @param corporateId
     * @param reqVo
     * @return
     */
    @PostMapping("queryList")
    @PreAuthorize(prems="customer:payRecord:queryClaimList")
    public Result<Page<QueryCustPriPayRecordRespVo>> queryList(@RequestHeader("corporateId") String corporateId, @RequestBody @Valid QueryCustPrivPayRecordReqVo reqVo) {
        reqVo.setCorporateId(Long.valueOf(corporateId));
        return Result.success(customerPrivatePayRecordService.queryList(reqVo));
    }

    /**
     * 认领打款-对私-编辑
     * @param addReqVo
     * @return
     */
    @PostMapping("updateRecord")
    @PreAuthorize(prems="customer:privatePayRecord:updateRecord")
    public Result<Boolean> updateRecord(@RequestBody AddCustPrivatePayRecordReqVo addReqVo){
        return Result.success(customerPrivatePayRecordService.updateRecord(addReqVo));
    }

    /**
     * 认领打款-对私-金额统计
     * @param corporateId
     * @param reqVo
     * @return
     */
    @PostMapping("/amountStatistics")
    @PreAuthorize(prems="customer:payRecord:queryClaimList")
    public Result<PrivatePayRecordStatisticsRespVo> amountStatistics(@RequestHeader("corporateId") String corporateId, @RequestBody QueryCustPrivPayRecordReqVo reqVo) {
        reqVo.setCorporateId(Long.valueOf(corporateId));
        return Result.success(customerPrivatePayRecordService.amountStatistics(reqVo));
    }

    /**
     * 导入对私打款记录
     * @param userId
     * @param corporateId
     * @param fileUrl
     */
    @GetMapping("/importExcel")
    @PreAuthorize(prems = "xhs:customer:payRecord:importExcel")
    public Result<String> importExcel(@RequestHeader String userId,
                                      @RequestHeader Long corporateId,
                                      @RequestParam String fileUrl) {
        //todo excel不知道能不能存图片
        customerPrivatePayRecordService.importExcel(userId, corporateId, fileUrl);
        return Result.success();
    }

    /**
     * 认领对私打款导出
     * @param corporateId
     * @param userId
     * @param reqVo
     * @return
     */
    @PostMapping("/exportByClaim")
    @PreAuthorize(prems="customer:payRecord:queryClaimList")
    public Result<Boolean> exportByClaim(@RequestHeader String corporateId, @RequestHeader String userId, @RequestBody QueryCustPrivPayRecordReqVo reqVo) {
        reqVo.setCorporateId(Long.valueOf(corporateId));
        reqVo.setUserId(userId);
        return Result.success(privatePayByClaimRecordExportService.executeExport(reqVo, ExportTypeEnum.CLAIM_BY_PRIVATE_RECORD_LIST, userId, ExportPrivatePayByClaimRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }

    /**
     * 对私打款记录
     * @param corporateId
     * @param reqVo
     * @return
     */
    @PostMapping("/pageList")
    @PreAuthorize(prems="customer:payRecord:pageList")
    public Result<Page<CustPriPayRecordPageRespVo>> page(@RequestHeader("corporateId") String corporateId, @RequestBody @Valid QueryCustPrivPayRecordReqVo reqVo) {
        reqVo.setCorporateId(Long.valueOf(corporateId));
        return Result.success(customerPrivatePayRecordService.pageList(reqVo));
    }


    /**
     * 对私打款页面-金额统计
     * @param corporateId
     * @param reqVo
     * @return
     */
    @PostMapping("/amountStatisticsTwo")
    @PreAuthorize(prems="customer:payRecord:pageList")
    public Result<String> amountStatisticsTwo(@RequestHeader("corporateId") String corporateId, @RequestBody QueryCustPrivPayRecordReqVo reqVo){
        reqVo.setCorporateId(Long.valueOf(corporateId));
        return Result.success(customerPrivatePayRecordService.amountStatisticsTwo(reqVo));
    }


    /**
     * 批量审批
     */
    @PostMapping("/batchApprove")
    @PreAuthorize(prems="customer:payRecord:batchApprove")
    public Result<Boolean> batchApprove(@RequestBody BatchApprovePrivatePayRecordReqVo param){
        return Result.success(customerPrivatePayRecordService.batchApprove(param));
    }


    /**
     * 对私打款导出
     * @param corporateId
     * @param userId
     * @param reqVo
     * @return
     */
    @PostMapping("/export")
    @PreAuthorize(prems="customer:payRecord:export")
    public Result<Boolean> exportList(@RequestHeader String corporateId, @RequestHeader String userId, @RequestBody QueryCustPrivPayRecordReqVo reqVo) {
        reqVo.setCorporateId(Long.valueOf(corporateId));
        reqVo.setUserId(userId);
        return Result.success(customerPrivatePayRecordExportService.executeExport(reqVo, ExportTypeEnum.CLAIM_RECORD_LIST, userId, ExportPrivatePayRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }

//    /**
//     * 对私打款消息配置
//     * @param param
//     * @return
//     */
//    @PostMapping("/msgConfig")
//    public Result<Boolean> msgConfig(@RequestBody PrivatePayMsgConfigReqVo param){
//        return Result.success(customerPrivatePayRecordService.msgConfig(param));
//    }
//
//    /**
//     * 获取对私打款消息配置
//     * @return
//     */
//    @GetMapping("/getMsgConfigInfo")
//    public Result<PrivatePayMsgConfigReqVo> getMsgConfigInfo() {
//        return Result.success(customerPrivatePayRecordService.getMsgConfigInfo());
//    }

}
