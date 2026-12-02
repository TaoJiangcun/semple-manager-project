package com.semple.manager.base.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.bean.vo.ExportCustomerBillVo;
import com.semple.manager.base.bean.vo.ExportTransRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.CustomerBillExportServiceImpl;
import com.semple.manager.base.service.CustomerBillService;
import com.semple.manager.base.vo.req.GetCustBillReqVo;
import com.semple.manager.base.vo.req.QueryTransRecordListReqVo;
import com.semple.manager.base.vo.resp.QueryCustomerBillRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/***
 * 对账单
 * @author aofaming
 * @date 2025/11/13 14:05
 */
@RestController
@RequestMapping("customerBill/")
public class CustomerBillController {


    @Autowired
    private CustomerBillService customerBillService;


    @Autowired
    private CustomerBillExportServiceImpl customerBillExportService;
    /**
     * 查询对账单列表
     * @param reqVo
     * @param corporateId
     * @return
     */
    @PostMapping("queryList")
    @PreAuthorize(prems = "customer:bill:list")
    public Result<Page<QueryCustomerBillRespVo>> queryList(@RequestBody GetCustBillReqVo reqVo, @RequestHeader Long corporateId){
        reqVo.setCorporateId(corporateId);
        return Result.success(customerBillService.queryList(reqVo));
    }

    /**
     * 导出对账单
     * @param reqVo
     * @param userId
     * @param corporateId
     * @return
     */
    @PostMapping("exportData")
    @PreAuthorize(prems = "customer:bill:list")
    public Result<Boolean> exportExcel(@RequestBody GetCustBillReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerBillExportService.executeExport(reqVo, ExportTypeEnum.CUSTOMER_Bill_LIST, userId, ExportCustomerBillVo.class, ExportSourceTypeEnum.OCEAN));
    }
}
