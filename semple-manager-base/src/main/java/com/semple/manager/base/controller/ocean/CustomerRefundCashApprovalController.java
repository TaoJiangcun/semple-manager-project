package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.ocean.InvoiceRed;
import com.semple.manager.base.bean.vo.ExportCustomerRefundCashRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.CustomerRefundCashApprovalExportServiceImpl;
import com.semple.manager.base.export.service.ocean.CustomerRefundCashApprovalListExportServiceImpl;
import com.semple.manager.base.service.ocean.CustomerRefundCashApprovalService;
import com.semple.manager.base.vo.req.AddApprovalFilesReqVo;
import com.semple.manager.base.vo.req.AddCustomerRefundCashApprovalReqVo;
import com.semple.manager.base.vo.req.ApprovalPageReqVo;
import com.semple.manager.base.vo.req.QueryCustomerRefundCashReqVo;
import com.semple.manager.base.vo.resp.ExportCustomerRefundCashRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerRefundCashApprovalRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerRefundCashRespVo;
import com.semple.manager.base.vo.resp.RefundCashApprovalRespVo;
import com.semple.manager.base.vo.resp.ocean.QueryCustomerRefundCashPageTitleSumRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @author longfei
 * @classname CustomerRefundCashApprovalController
 * @date 2024-11-06 18:10
 * @description 退现金审批
 */
@RestController
@RequestMapping("/customerRefundCashApproval")
public class CustomerRefundCashApprovalController {
    @Autowired
    private CustomerRefundCashApprovalService customerRefundCashApprovalService;

    @Autowired
    private CustomerRefundCashApprovalExportServiceImpl customerRefundCashApprovalExportService;

    @Autowired
    private CustomerRefundCashApprovalListExportServiceImpl customerRefundCashApprovalListExportService;

    /**
     * @author longfei
     * @date 2024-11-08 10:06:48
     * @description 提交审批
     */
    @PostMapping("/submitApproval")
    @PreAuthorize(prems = "customerRefundCashApproval:submitApproval")
    public Result<Boolean> submitApproval(
            @Valid @RequestBody AddCustomerRefundCashApprovalReqVo addCustomerRefundCashApprovalReqVo,
            @RequestHeader Long corporateId,
            @RequestHeader String userId) {
        return Result.success(customerRefundCashApprovalService.submitApproval(addCustomerRefundCashApprovalReqVo, corporateId, userId));
    }

    @GetMapping("/callback/updateApprovalStatus")
    public Result<Boolean> updateApprovalStatus(@RequestParam String approvalCode, @RequestParam String approvalStatus) {
        return Result.success(customerRefundCashApprovalService.updateApprovalStatus(approvalCode, approvalStatus));
    }

    @GetMapping("/find/page/approval")
    @PreAuthorize(prems = "customerRefundCashApproval:find:approval")
    public Result<Page<QueryCustomerRefundCashApprovalRespVo>> findCustomerRefundCashApprovalPage(@RequestHeader Long corporateId, ApprovalPageReqVo approvalPageReqVo) {
        approvalPageReqVo.setCorporateId(corporateId);
        return Result.success(customerRefundCashApprovalService.queryAprovalPage(approvalPageReqVo));
    }

    @GetMapping("/query/page/title")
    @PreAuthorize(prems = "customerRefundCashApproval:find:approval")
    public Result<QueryCustomerRefundCashPageTitleSumRespVo> queryPageTitle(@RequestHeader Long corporateId, ApprovalPageReqVo reqVo){
        reqVo.setCorporateId(corporateId);
        return Result.success(customerRefundCashApprovalService.queryPageTitle(reqVo));
    }

    @GetMapping("/export/approval/record")
    @PreAuthorize(prems = "customerRefundCash:export:approval:record")
    public Result<Boolean> exportCustomerRefundCashApprovalRecord(@RequestHeader Long corporateId, @RequestHeader String userId, ApprovalPageReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerRefundCashApprovalListExportService.executeExport(reqVo, ExportTypeEnum.CUSTOMER_APPROVAL_REFUND_LIST, userId, ExportCustomerRefundCashRespVo.class, ExportSourceTypeEnum.OCEAN));
    }
    @GetMapping("/find/page/record")
    @PreAuthorize(prems = "customerRefundCash:find:record")
    public Result<Page<QueryCustomerRefundCashRespVo>> findCustomerRefundCashPage(@RequestHeader Long corporateId, QueryCustomerRefundCashReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerRefundCashApprovalService.queryPage(reqVo));
    }

    @GetMapping("/export/record")
    @PreAuthorize(prems = "customerRefundCash:export:record")
    public Result<Boolean> exportCustomerRefundCashRecord(@RequestHeader Long corporateId, @RequestHeader String userId, QueryCustomerRefundCashReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerRefundCashApprovalExportService.executeExport(reqVo, ExportTypeEnum.CUSTOMER_REFUND_LIST, userId, ExportCustomerRefundCashRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }


    /**
     * 识别红字发票信息
     * @param file 发票文件url
     * @return
     */
    @PostMapping("/identifyRedInvoice")
    public Result<InvoiceRed> identifyRedInvoice(@RequestBody AddApprovalFilesReqVo file) {
        return Result.success(customerRefundCashApprovalService.getImportInvoiceAmount(file));
    }


    /**
     * 获取红票信息
     * @param redInvoiceId 红票id
     * @return
     */
    @GetMapping("/queryInvoiceRedById")
    public Result<InvoiceRed> queryInvoiceRedById(@RequestParam Long redInvoiceId) {
        return Result.success(customerRefundCashApprovalService.queryInvoiceRedById(redInvoiceId));
    }


    /**
     * 退现金详情
     * @param id
     * @return
     */
    @GetMapping("/detail")
    public Result<RefundCashApprovalRespVo> detail(@RequestParam Long id) {
        return Result.success(customerRefundCashApprovalService.detail(id));
    }


    /**
     * 导出详情项
     * @param id
     * @return
     */
    @GetMapping("/exportDetailItem")
    public Result<String> exportDetailItem(@RequestParam Long id) {
        return Result.success(customerRefundCashApprovalService.exportDetailItem(id));
    }


}
