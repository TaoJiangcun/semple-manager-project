package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.CustPayRecordVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.CustPaymentInvoiceStatsDetailExportServiceImpl;
import com.semple.manager.base.export.service.ocean.CustPaymentInvoiceStatsExportServiceImpl;
import com.semple.manager.base.export.service.ocean.CustomerPayClaimRecordExportServiceImpl;
import com.semple.manager.base.export.service.ocean.CustomerPayRecordExportServiceImpl;
import com.semple.manager.base.service.ocean.CustomerPayRecordService;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName CustomerPayRecordController
 * @Description 客户对公打款记录
 * @Author aofaming
 * @Date 2024/8/5 14:32
 * @Version 1.0
 */
@RestController
@RequestMapping("customer/payRecord/")
public class CustomerPayRecordController {


    @Autowired
    private CustomerPayRecordService customerPayRecordService;

    @Autowired
    private CustomerPayRecordExportServiceImpl customerPayRecordExportService;

    @Autowired
    private CustomerPayClaimRecordExportServiceImpl customerPayClaimRecordExportService;

    @Autowired
    private CustPaymentInvoiceStatsExportServiceImpl custPaymentInvoiceStatsExportService;

    @Autowired
    private CustPaymentInvoiceStatsDetailExportServiceImpl custPaymentInvoiceStatsDetailExportService;

    /***
     * 添加对公打款记录 补录对公打款单
     * @author aofaming
     * @date 2024/8/5 14:36
     * @param reqVo
     * @return Result<Integer>
     */
    @PostMapping("add")
    @PreAuthorize(prems = "customer:payRecord:add")
    public Result<Integer> add(@Valid @RequestBody AddCustPayRecordReqVo reqVo) {
        return Result.success(customerPayRecordService.add(reqVo));
    }


    /***
     * 添加对公打款记录 补录对公打款单 确认提交
     * @author aofaming
     * @date 2024/8/5 14:36
     * @param reqVo
     * @return Result<Integer>
     */
    @PostMapping("submit")
    @PreAuthorize(prems = "customer:payRecord:add")
    public Result<Integer> submit(@Valid @RequestBody AddCustPayRecordReqVo reqVo) {
        return Result.success(customerPayRecordService.submit(reqVo));
    }

    /***
     * 开票统计列表页
     * @author feilong
     * @date 2026/3/3 11:04
     * @param reqVo
     * @return Result<Page<QueryCustPaymentInvoiceStatsRespVo>>
     */
    @GetMapping("queryPaymentInvoiceStats")
    @PreAuthorize(prems = "invoiceStats")
    public Result<Page<QueryCustPaymentInvoiceStatsRespVo>> queryPaymentInvoiceStats(@RequestHeader Long corporateId,QueryPaymentInvoiceStatsReqVo reqVo){
        reqVo.setCorporateId(corporateId);
        return Result.success(customerPayRecordService.queryPaymentInvoiceStats(reqVo));
    }
    /***
     * 开票统计列表页数据导出
     * @author feilong
     * @date 2026/3/3 11:04
     * @param reqVo
     * @return Result<Boolean>
     */
    @GetMapping("export/paymentInvoiceStats")
    @PreAuthorize(prems = "invoiceStats:export")
    public Result<Boolean> exportData(QueryPaymentInvoiceStatsReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(custPaymentInvoiceStatsExportService.executeExport(reqVo, ExportTypeEnum.INVOICE_STATS_LIST, userId, ExportCustPaymentInvoiceStatsRespVo.class, ExportSourceTypeEnum.OCEAN));
    }

    /***
     * 开票统计列表页标题数据展示
     * @author feilong
     * @date 2026/3/3 11:04
     * @param reqVo
     * @return Result<QueryPaymentInvoiceStatsRespVo>
     */
    @GetMapping("queryPaymentInvoiceStatsTitle")
    @PreAuthorize(prems = "invoiceStats")
    public Result<QueryPaymentInvoiceStatsRespVo> queryPaymentInvoiceStatsTitle(@RequestHeader Long corporateId,QueryPaymentInvoiceStatsReqVo reqVo){
        reqVo.setCorporateId(corporateId);
        return Result.success(customerPayRecordService.queryPaymentInvoiceStatsTitle(reqVo));
    }




    /***
     * 开票统计详情列表页
     * @author feilong
     * @date 2026/3/3 11:04
     * @param reqVo
     * @return Result<Page<QueryCustPaymentInvoiceStatsDetailRespVo>>
     */
    @GetMapping("queryPaymentInvoiceStatsDetail")
    @PreAuthorize(prems = "invoiceStats")
    public Result<Page<QueryCustPaymentInvoiceStatsDetailRespVo>> queryPaymentInvoiceStatsDetail(@RequestHeader Long corporateId,QueryPaymentInvoiceStatsReqVo reqVo){
        reqVo.setCorporateId(corporateId);
        return Result.success(customerPayRecordService.queryPaymentInvoiceStatsDetail(reqVo));
    }

    /***
     * 开票统计详情列表页数据导出
     * @author feilong
     * @date 2026/3/3 11:04
     * @param reqVo
     * @return Result<Boolean>
     */
    @GetMapping("export/paymentInvoiceStatsDetail")
    @PreAuthorize(prems = "invoiceStats:export")
    public Result<Boolean> exportPaymentInvoiceStats(QueryPaymentInvoiceStatsReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(custPaymentInvoiceStatsDetailExportService.executeExport(reqVo, ExportTypeEnum.PAYMENT_DETAIL_LIST, userId, ExportCustPaymentInvoiceStatsDetailRespVo.class, ExportSourceTypeEnum.OCEAN));
    }
    /**
     * @author feilong
     * @date 2026/3/4 16:11
     * @param reqVo
     * @return BigDecimal
     * @description 开票统计打款明显页，抬头数据统计
     */
    @GetMapping("queryPaymentInvoiceStatsDetailSum")
    @PreAuthorize(prems = "invoiceStats")
    public Result<BigDecimal> queryPaymentInvoiceStatsDetailSum(@RequestHeader Long corporateId,QueryPaymentInvoiceStatsReqVo reqVo){
        reqVo.setCorporateId(corporateId);
        return Result.success(customerPayRecordService.queryPaymentInvoiceStatsDetailSum(reqVo));
    }
    /***
     * 查询对公打款记录列表
     * @author aofaming
     * @date 2024/8/5 14:36
     * @param reqVo
     * @return Result<Page < QueryCustPayRecordListRespVo>> 
     */
    @PostMapping("queryList")
    @PreAuthorize(prems = "customer:payRecord:queryList")
    public Result<QueryPayRecordRespVo> queryList(@RequestHeader Long corporateId, @Valid @RequestBody QueryCustPayRecordListReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerPayRecordService.queryList(reqVo));
    }


    /***
     * 导出对公打款记录
     * @author aofaming
     * @date 2024/8/5 14:38
     * @return Result
     */
    @GetMapping("exportData")
    @PreAuthorize(prems = "customer:payRecord:exportData")
    public Result<Boolean> exportData(QueryCustPayRecordListReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerPayRecordExportService.executeExport(reqVo, ExportTypeEnum.PAY_RECORD_LIST, userId, CustPayRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }


    /***
     * 分页查询已认领打款记录30150187
     * @author aofaming
     * @date 2024/8/6 16:53
     * @param reqVo
     * @return Result<Page<QueryClaimListRespVo>>
     */
    @PostMapping("queryClaimList")
    @PreAuthorize(prems = "customer:payRecord:queryClaimList")
    public Result<Page<QueryClaimListRespVo>> queryClaimList(@Valid @RequestBody QueryClaimListReqVo reqVo,@RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerPayRecordService.queryClaimList(reqVo));
    }

    /***
     * 导出对公认领打款记录
     * @author aofaming
     * @date 2024/8/5 14:38
     * @return Result
     */
    @GetMapping("export/claimData")
    @PreAuthorize(prems = "customer:payRecord:exportClaimData")
    public Result<Boolean> exportData(QueryClaimListReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerPayClaimRecordExportService.executeExport(reqVo, ExportTypeEnum.PAY_CLAIM_RECORD_LIST, userId, ExportClaimListRespVo.class, ExportSourceTypeEnum.OCEAN));
    }

    /***
     * 查询对公打款记录
     * @author aofaming
     * @date 2024/8/7 10:49
       * @param reqVo 
       * @return Result<Page<GetPayRecordRespVo>> 
     */
    @PostMapping("getPayRecord")
    public Result<Page<GetPayRecordRespVo>> getPayRecord(@Valid @RequestBody GetPayRecordReqVo reqVo){
        return Result.success(customerPayRecordService.getPayRecord(reqVo));
    }



    /****
     * 认领打款
     * @author aofaming
     * @date 2024/8/7 10:06
       * @param id 
 * @param custId 
       * @return Result 
     */
    @PutMapping("updatePayRecord/{id}")
    @PreAuthorize(prems = "customer:payRecord:updatePayRecord")
    public Result updatePayRecord(@PathVariable("id") String id,@RequestBody UpdatePayRecoredReqVo reqVo){
        customerPayRecordService.updatePayRecord(id,reqVo.getCustId());
        return Result.success();
    }
    
    /***
     * 
     * @author aofaming
     * @date 2024/8/31 14:03
       
       * @return Result<List<GetPayRecordStatusRespVo>> 
     */
    @GetMapping("getStatusSum")
    @PreAuthorize(prems = "customer:payRecord:queryList")
    public Result<List<GetPayRecordStatusRespVo>> getStatusSum(@RequestParam(value = "payAcctId",required = false)  Long payAcctId,
                                                               @RequestParam(value = "payAcctNo",required = false)  String payAcctNo,
                                                               @RequestParam(value = "receiptId",required = false)  Long receiptId,
                                                               @RequestParam(value = "receiptNoId",required = false)  Long receiptNoId,
                                                               @RequestParam(value = "payAmount",required = false)  BigDecimal amount,
                                                               @RequestParam(value = "startTime",required = false)  String startTime,
                                                               @RequestParam(value = "endTime",required = false)  String endTime,
                                                               @RequestParam(value = "claimStatus",required = false)  String claimStatus,
                                                               @RequestParam(value = "responsId",required = false)  String responsId,
                                                               @RequestParam(value = "custId", required = false) String custId
    ){
        return Result.success(customerPayRecordService.getStatusSum(payAcctId,payAcctNo,receiptId,receiptNoId,amount,startTime,endTime,claimStatus,responsId, custId));
    }


    /***
     * 跟新已认领打款记录所属客户
     * @param reqVo
     * @return
     */
    @PreAuthorize(prems = "customer:payRecord:updatePayRecordCust")
    @PostMapping("updatePayRecordCust")
    public Result  updatePayRecordCust(@RequestBody UpdatePayRecordCustReqVo reqVo,@RequestHeader Long corporateId){
        customerPayRecordService.updatePayRecordCust(reqVo,corporateId);
        return Result.success();
    }

    /***
     * 获取主体 打款金额，开票金额，未开票金额
     * @param corporateId
     * @param companyNames
     * @param startDate
     * @param endDate
     * @return
     */
    @GetMapping("getSubjectInvoiceAmount")
    public Result<List<SubjectInvoiceAmountRespVo>> getSubjectInvoiceAmount(@RequestParam("corporateId") Long corporateId,
                                                                            @RequestParam("companyNames") List<String> companyNames,
                                                                            @RequestParam("custId")String custId,
                                                                            @RequestParam(value = "startDate",required = false) String startDate,
                                                                            @RequestParam("endDate") String endDate){
        return  Result.success(customerPayRecordService.getSubjectInvoiceAmount(corporateId, companyNames, custId,startDate, endDate));
    }


    /***
     * 获取主体 打款金额，开票金额，未开票金额
     * @param corporateId
     * @param companyNames
     * @param startDate
     * @param endDate
     * @return
     */
    @GetMapping("getCustSubjectPayAmount")
    public Result<List<SubjectInvoiceAmountRespVo>> getCustSubjectPayAmount(@RequestParam("corporateId") Long corporateId,
                                                                            @RequestParam("custId") String custId,
                                                                            @RequestParam(value = "startDate",required = false) String startDate,
                                                                            @RequestParam("endDate") String endDate){
        return  Result.success(customerPayRecordService.getCustSubjectPayAmount(corporateId, custId, startDate, endDate));
    }

    /**
     * 情况异常数据（认领后卡片没置灰）
     */
    @GetMapping("cleanMsg")
    public void cleanMsg() {
        customerPayRecordService.cleanMsg();
    }

}
