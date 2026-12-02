package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportRedInvoiceApprovalRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.RedInvoiceApprovalExportServiceImpl;
import com.semple.manager.base.service.ocean.RedInvoiceApprovalService;
import com.semple.manager.base.vo.req.AddRedInvoiceApproval;
import com.semple.manager.base.vo.req.InvoiceApprovalPageReqVo;
import com.semple.manager.base.vo.resp.QueryRedInvoiceApprovalDetailRespVo;
import com.semple.manager.base.vo.resp.QueryRedInvoiceApprovalRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年05月13日 10:47
 * @description 巨量红票审批
 */
@RestController
@RequestMapping("/redInvoiceApproval")
public class RedInvoiceApprovalController {
    @Autowired
    private RedInvoiceApprovalService redInvoiceApprovalService;
    @Autowired
    private RedInvoiceApprovalExportServiceImpl invoiceApprovalExportServiceImpl;

    @PostMapping("/submitApproval")
    @PreAuthorize(prems = "redInvoiceApproval:submit")
    public Result<Boolean> submitApproval(
            @Valid @RequestBody AddRedInvoiceApproval addRedInvoiceApproval,
            @RequestHeader("corporateId") Long corporateId,
            @RequestHeader("userId") String userId
    ){
        return Result.success(redInvoiceApprovalService.submitApproval(addRedInvoiceApproval,corporateId,userId));
    }

    @GetMapping("/callback/updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestParam("approvalCode") String approvalCode, @RequestParam("approvalStatus") String approvalStatus){
        return Result.success(redInvoiceApprovalService.updateApprovalStatus(approvalCode,approvalStatus));
    }

    @GetMapping("/find/page/redInvoiceApproval")
    @PreAuthorize(prems = "redInvoiceApproval:page")
    public Result<Page<QueryRedInvoiceApprovalRespVo>> findRedInvoiceApprovalPage(
            @RequestHeader("corporateId") Long corporateId,
            @RequestParam(required = false, value = "custId") String custId,
            @RequestParam(required = false, value = "invoiceTitleId") Long invoiceTitleId,
            @RequestParam(required = false, value = "invoiceSubject") String invoiceSubject,
            @RequestParam(required = false, value = "approvalStatusCode") String approvalStatusCode,
            @RequestParam(required = false, value = "amount") BigDecimal amount,
            @RequestParam(required = false, value = "blueInvoiceNumber") String blueInvoiceNumber,
            @RequestParam(required = false, value = "redInvoiceNum") String redInvoiceNum,
            @RequestParam(required = false, value = "id") Long id,
            @RequestParam(required = false, value = "startDay") String startDay,
            @RequestParam(required = false, value = "endDay") String endDay,
            @RequestParam(defaultValue = "1") Integer pageIndex,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {

        return Result.success(redInvoiceApprovalService.findRedInvoiceApprovalPage(corporateId, custId, invoiceTitleId, invoiceSubject, approvalStatusCode, amount, blueInvoiceNumber, redInvoiceNum, id,startDay,endDay, pageIndex, pageSize));
    }
    @GetMapping("/find/detail")
    @PreAuthorize(prems = "redInvoiceApproval:detail")
    public Result<QueryRedInvoiceApprovalDetailRespVo> findRedInvoiceApprovalDetail(@RequestParam("id") Long id){
        return Result.success(redInvoiceApprovalService.findRedInvoiceApprovalDetail(id));
    }

    @GetMapping("/exportRedInvoiceApproval")
    @PreAuthorize(prems = "redInvoiceApproval:export")
    public Result<Boolean> exportInvoiceApprovalRecord(@RequestHeader Long corporateId, @RequestHeader String userId, InvoiceApprovalPageReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(invoiceApprovalExportServiceImpl.executeExport(reqVo, ExportTypeEnum.RED_INVOICE_APPROVAL, userId, ExportRedInvoiceApprovalRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }

}
