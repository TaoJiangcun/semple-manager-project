package com.semple.manager.base.controller.ocean;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportInvoiceApprovalRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.InvoiceApprovalExportServiceImpl;
import com.semple.manager.base.export.service.ocean.PaymentInvoiceStatsDetailExportServiceImpl;
import com.semple.manager.base.service.ocean.InvoiceApprovalService;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author longfei
 * @classname InvoiceApprovalController
 * @date 2024-11-15 17:39
 * @description TODO
 */
@RestController
@RequestMapping("/invoiceApproval")
public class InvoiceApprovalController {

    @Autowired
    private InvoiceApprovalService invoiceApprovalService;

    @Autowired
    private InvoiceApprovalExportServiceImpl invoiceApprovalExportService;
    @Autowired
    private PaymentInvoiceStatsDetailExportServiceImpl paymentInvoiceStatsDetailExportService;

    @PostMapping("/submitApproval")
    @PreAuthorize(prems = "invoiceApproval:submitApproval")
    public Result<Boolean> submitApproval(
            @Valid @RequestBody AddInvoiceApprovalReqVo addInvoiceApprovalReqVo,
            @RequestHeader Long corporateId,
            @RequestHeader String userId) {
        return Result.success(invoiceApprovalService.submitApproval(addInvoiceApprovalReqVo, corporateId, userId));
    }

    @GetMapping("/callback/updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus) {
        return Result.success(invoiceApprovalService.updateApprovalStatus(approvalCode, approvalStatus));
    }


    @PostMapping("/isExistPostPaymentNotPay")
    public Result<Boolean> isExistPostPaymentNotPay(@Valid @RequestBody QueryIsExistInvoiceApprovalReqVo queryIsExistInvoiceApprovalReqVo){
        return Result.success(invoiceApprovalService.isExistPostPaymentNotPay(queryIsExistInvoiceApprovalReqVo));
    }

    @GetMapping("/find/page/invoiceApproval")
    @PreAuthorize(prems = "invoiceApproval:find:page")
    public Result<Page<QueryInvoiceApprovalRespVo>> findAdvancesInfoPage(@RequestHeader("corporateId") Long corporateId, InvoiceApprovalPageReqVo invoiceApprovalPageReqVo) {
        invoiceApprovalPageReqVo.setCorporateId(corporateId);
        return Result.success(invoiceApprovalService.findInvoiceApprovalPage(invoiceApprovalPageReqVo));
    }

    @GetMapping("/exportInvoiceApproval")
    @PreAuthorize(prems = "invoiceApproval:export")
    public Result<Boolean> exportInvoiceApprovalRecord(@RequestHeader Long corporateId, @RequestHeader String userId, InvoiceApprovalPageReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        ExportTypeEnum exportTypeEnum = ObjectUtil.equal(reqVo.getApplyType(), 1) ? ExportTypeEnum.INVOICE_APPROVAL_PAY : ExportTypeEnum.INVOICE_APPROVAL_OPEN;
        return Result.success(invoiceApprovalExportService.executeExport(reqVo, exportTypeEnum, userId, ExportInvoiceApprovalRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }

    /**
     * 查询可开票金额
     * @param custId 客户打款账户id
     * @param invoiceTitle 开票抬头（客户打款账户名称）
     * @param invoiceSubject 开票主体名称
     * @return
     */
    @GetMapping("/findInvoiceAmount")
    public Result<QueryInvoiceAmountRespVO> findInvoiceAmount(@RequestParam String custId, @RequestParam String invoiceTitle, @RequestParam String invoiceSubject) {
        return Result.success(invoiceApprovalService.findInvoiceAmount(custId, invoiceTitle, invoiceSubject,""));
    }

    /**
     * 查询可退款金额
     * @param payAccountId 客户打款账户id
     * @param recipientInfoId 公司收款账户id
     * @return
     */
    @GetMapping("/findRefundableAmount")
    public Result<QueryRefundableAmountRespVO> findRefundableAmount(@RequestHeader("corporateId") Long corporateId,@RequestParam Long payAccountId, @RequestParam Long recipientInfoId) {
        return Result.success(invoiceApprovalService.findRefundableAmount(corporateId, payAccountId, recipientInfoId));
    }


    /***
     * 按照金额查询开票记录
     * @return
     */
    @PostMapping("/queryInvoicePayRecord")
    @PreAuthorize(prems = "invoiceApproval:submitApproval")
    public Result<InvoicePayListRespVo>  queryInvoicePayRecord(@RequestHeader("corporateId") Long corporateId,@RequestBody @Valid QueryInvoicePayRecordReqVo reqVo,@RequestHeader("userId") String userId){
        return Result.success(invoiceApprovalService.queryInvoicePayRecord(reqVo, corporateId,userId, 1));
    }

    /**
     * 发票详情
     * @return
     */
    @PostMapping("/queryInvoiceDetailRecord")
    @PreAuthorize(prems = "invoiceApproval:query:detail")
    public Result<Page<InvoicePayRecordRespVo>> queryInvoiceDetailRecord(@RequestHeader("corporateId") Long corporateId,@RequestBody QueryInvoicePayRecordReqVo reqVo, @RequestHeader("userId") String userId) {
        return Result.success(invoiceApprovalService.queryInvoiceDetailRecord(reqVo,corporateId, userId));
    }


    /***
     * 按月开票获取可开票金额
     * @return
     */
    @PostMapping("/queryInvoicePayRecordByMon")
    public Result<List<InvoicePayRecordMonCountRespVo>> queryInvoicePayRecordByMon(@RequestHeader("corporateId") Long corporateId,@RequestBody @Valid QueryInvoicePayRecordMonCountReq reqVo) {
        return Result.success(invoiceApprovalService.queryInvoicePayRecordByMon(corporateId,reqVo));
    }

    /***
     * 获取开票记录详情
     * @return
     */
    @GetMapping("/queryDetail")
    public Result<QueryInvoiceApprovalDetailRespVo>  findInvoiceApprovalDetail(@RequestParam("id") String id){
        return Result.success(invoiceApprovalService.findInvoiceApprovalDetail(id));
    }

    /**
     * 导出开票详情列表
     * @param id
     * @return
     */
    @GetMapping("/exportInvoiceDetail")
    public Result<String> exportInvoiceDetail(@RequestHeader("corporateId")Long corporateId, @RequestParam Long id) {
        return Result.success(invoiceApprovalService.exportInvoiceDetail(corporateId,id));
    }


    @PostMapping("/saveRelation")
    public Result saveRelation(@RequestBody @Valid InvoiceApprovalRelationReqVo reqVo) {
        invoiceApprovalService.saveRelation(reqVo);
        return Result.success();
    }

    @GetMapping("/saveRelationCheck")
    public Result saveRelationCheck(@RequestParam("invoiceId")Long invoiceId) {
        return Result.success(invoiceApprovalService.saveRelationCheck(invoiceId));
    }


    @GetMapping("/queryRelationBlueInvoice")
    public Result<Page<QueryRelationBlueInvoiceRespVo>> queryRelationBlueInvoice(
            @RequestParam("invoiceMethod") Integer invoiceMethod,
            @RequestParam("custId") String custId,
            @RequestParam("invoiceTitleId") Long invoiceTitleId,
            @RequestParam("invoiceSubject") String invoiceSubject,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(invoiceApprovalService.queryRelationBlueInvoice(invoiceMethod,  custId, invoiceTitleId, invoiceSubject, amount, pageIndex, pageSize));
    }

    @GetMapping("/queryPaymentInvoiceStats")
    @PreAuthorize(prems = "invoiceStats")
    public Result<Page<QueryCustInvoiceStatsDetailRespVo>> queryPaymentInvoiceStatsDetail(@RequestHeader("corporateId") Long corporateId,QueryPaymentInvoiceStatsReqVo reqVo){
        reqVo.setCorporateId(corporateId);
        return Result.success(invoiceApprovalService.queryPaymentInvoiceStatsDetail(reqVo));
    }
    @GetMapping("/export/queryPaymentInvoiceStats")
    @PreAuthorize(prems = "invoiceStats:export")
    public Result<Boolean> exportQueryPaymentInvoiceStatsDetail(@RequestHeader("corporateId") Long corporateId,  @RequestHeader String userId,QueryPaymentInvoiceStatsReqVo reqVo){
        reqVo.setCorporateId(corporateId);
        return Result.success(paymentInvoiceStatsDetailExportService.executeExport(reqVo, ExportTypeEnum.INVOICE_DETAIL_LIST, userId, ExportCustInvoiceStatsDetailRespVo.class, ExportSourceTypeEnum.OCEAN));
    }
}
