package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportCustomerInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.CustomerInvoiceInformationExportServiceImpl;
import com.semple.manager.base.service.ocean.CustomerInvoiceInformatioService;
import com.semple.manager.base.vo.req.AddCustomerInvoiceInformatioReqVo;
import com.semple.manager.base.vo.req.QueryCustomerInfoPageReqVo;
import com.semple.manager.base.vo.req.ocean.InvoiceInformatioPageReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerInvoiceInformatioRespVo;
import com.semple.manager.base.vo.resp.ocean.ExportInvoiceInformationPageRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * @author longfei
 * @classname CustomerInvoiceInformatioController
 * @date 2024-11-18 09:55
 * @description 客户开票信息
 */
@RestController
@RequestMapping("/customerInvoiceInformatio")
public class CustomerInvoiceInformatioController {

    @Autowired
    private CustomerInvoiceInformatioService customerInvoiceInformatioService;

    @Autowired
    private CustomerInvoiceInformationExportServiceImpl customerInvoiceInformationExportService;

    @PostMapping("/add")
    @PreAuthorize(prems = "customerInvoiceInformatio:add")
    public Result<Boolean> addCustomerInvoiceInformatio(
            @Valid @RequestBody AddCustomerInvoiceInformatioReqVo addCustomerInvoiceInformatioReqVo,
            @RequestHeader("userId") String userId) {
        return Result.success(customerInvoiceInformatioService.addCustomerInvoiceInformatio(addCustomerInvoiceInformatioReqVo, userId));
    }

    @PutMapping("/update/{id}")
    @PreAuthorize(prems = "customerInvoiceInformatio:update")
    public Result<Boolean> updateCustomerInvoiceInformatio(
            @PathVariable("id") Long id,
            @RequestBody AddCustomerInvoiceInformatioReqVo addCustomerInvoiceInformatioReqVo,
            @RequestHeader("userId") String userId) {
        return Result.success(customerInvoiceInformatioService.updateCustomerInvoiceInformatio(id, addCustomerInvoiceInformatioReqVo, userId));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize(prems = "customerInvoiceInformatio:delete")
    public Result<Boolean> deleteCustomerInvoiceInformatio(@PathVariable("id") Long id, @RequestHeader("userId") String userId) {
        return Result.success(customerInvoiceInformatioService.deleteCustomerInvoiceInformatio(id, userId));
    }

    @GetMapping("/find/detail/{id}")
    public Result<QueryCustomerInvoiceInformatioRespVo> findDetail(@PathVariable("id") Long id) {
        return Result.success(customerInvoiceInformatioService.findDetail(id));
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "customerInvoiceInformatio:find")
    public Result<Page<QueryCustomerInvoiceInformatioRespVo>> findCustomerInvoiceInformatioPage(@RequestHeader Long corporateId, InvoiceInformatioPageReqVo param) {
        param.setCorporateId(corporateId);
        return Result.success(customerInvoiceInformatioService.findPage(param));
    }

    @GetMapping("/export")
    @PreAuthorize(prems = "customerInvoiceInformatio:export")
    public Result<Boolean> export(@RequestHeader Long corporateId, @RequestHeader String userId, QueryCustomerInfoPageReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerInvoiceInformationExportService.executeExport(reqVo, ExportTypeEnum.INVOICE_INFORMATION_LIST, userId, ExportInvoiceInformationPageRespVo.class, ExportSourceTypeEnum.OCEAN));
    }

    @GetMapping("/find/select")
    public Result<List<QueryCustomerInvoiceInformatioRespVo>> findSelect(
            @RequestParam(value = "custId", required = false) String custId,
            @RequestParam(value = "invoiceTitle", required = false) String invoiceTitle) {
        return Result.success(customerInvoiceInformatioService.findSelect(custId, invoiceTitle));
    }
}
