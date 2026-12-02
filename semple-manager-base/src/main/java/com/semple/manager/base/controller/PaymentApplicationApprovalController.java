package com.semple.manager.base.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.PaymentApplicationExportServiceImpl;
import com.semple.manager.base.service.PaymentApplicationApprovalService;
import com.semple.manager.base.vo.req.QueryCustomerInfoPageReqVo;
import com.semple.manager.base.vo.req.SubmitPaymentApplicationApproval;
import com.semple.manager.base.vo.req.ocean.PaymentApplicationPageReqVo;
import com.semple.manager.base.vo.resp.QueryPaymentApplicationApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryPaymentApplicationApprovalTitleSumRespVo;
import com.semple.manager.base.vo.resp.ocean.ExportPaymentApplicationRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author feilong
 * @date 2026年01月16日 14:02
 * @description
 */
@RestController
@RequestMapping("/paymentApplicationApproval")
public class PaymentApplicationApprovalController {

    @Autowired
    private PaymentApplicationApprovalService paymentApplicationApprovalService;

    @Autowired
    private PaymentApplicationExportServiceImpl paymentApplicationExportService;

    @RequestMapping("/submitApproval")
    @PreAuthorize(prems = "paymentApplication:submitApproval")
    public Result<Boolean> submitApproval(@RequestBody SubmitPaymentApplicationApproval submitPaymentApplicationApproval,
                                          @RequestHeader Long corporateId, @RequestHeader String userId) {
        return Result.success(paymentApplicationApprovalService.submitApproval(submitPaymentApplicationApproval, corporateId, userId));
    }


    @GetMapping("/callback/updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestParam String approvalCode, @RequestParam String approvalStatus) {
        return Result.success(paymentApplicationApprovalService.updateApprovalStatus(approvalCode, approvalStatus));
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "paymentApplication:findPage")
    public Result<Page<QueryPaymentApplicationApprovalRespVo>> findPaymentApplicationApprovalList(PaymentApplicationPageReqVo param, @RequestHeader Long corporateId){
        param.setCorporateId(corporateId);
        return Result.success(paymentApplicationApprovalService.findPaymentApplicationApprovalList(param));
    }

    @GetMapping("/query/titleSum")
    @PreAuthorize(prems = "paymentApplication:findPage")
    public Result<QueryPaymentApplicationApprovalTitleSumRespVo> queryPaymentApplicationApprovalTitleSum(PaymentApplicationPageReqVo param,@RequestHeader Long corporateId){
        param.setCorporateId(corporateId);
        return Result.success(paymentApplicationApprovalService.queryPaymentApplicationApprovalTitleSum(param));
    }


    @GetMapping("/export")
    @PreAuthorize(prems = "paymentApplication:export")
    public Result<Boolean> export(@RequestHeader Long corporateId, @RequestHeader String userId, QueryCustomerInfoPageReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(paymentApplicationExportService.executeExport(reqVo, ExportTypeEnum.PAYMENT_APPLICATION_LIST, userId, ExportPaymentApplicationRespVo.class, ExportSourceTypeEnum.OCEAN));
    }


}
