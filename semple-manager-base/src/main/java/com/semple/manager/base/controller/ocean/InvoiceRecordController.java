package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportInvoiceRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.InvoiceRecordExportServiceImpl;
import com.semple.manager.base.service.ocean.InvoiceRecordService;
import com.semple.manager.base.vo.req.QueryInvoiceRecordReqVo;
import com.semple.manager.base.vo.resp.QueryInvoiceRecordRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author longfei
 * @classname InvoiceRecordController
 * @date 2024-11-18 09:47
 * @description 开票记录控制器
 */
@RestController
@RequestMapping("/invoiceRecord")
public class InvoiceRecordController {

    @Autowired
    private InvoiceRecordService invoiceRecordService;

    @Autowired
    private InvoiceRecordExportServiceImpl invoiceRecordExportService;

    @GetMapping("/find/page")
    @PreAuthorize(prems = "invoiceRecord:find")
    public Result<Page<QueryInvoiceRecordRespVo>> findInvoiceRecordPage(@RequestHeader("corporateId") Long corporateId, QueryInvoiceRecordReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(invoiceRecordService.findInvoiceRecordPage(reqVo));
    }

    @GetMapping("/export/invoiceRecord")
    @PreAuthorize(prems = "invoiceRecord:export")
    public Result<Boolean> exportCustInfoRecord(@RequestHeader("corporateId") Long corporateId, @RequestHeader String userId, QueryInvoiceRecordReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(invoiceRecordExportService.executeExport(reqVo, ExportTypeEnum.INVOICE_RECORD_LIST, userId, ExportInvoiceRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }
}
