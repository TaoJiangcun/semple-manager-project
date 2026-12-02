package com.semple.manager.base.controller.ocean;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.ocean.CustomerReserveAcct;
import com.semple.manager.base.bean.vo.ExportCustomerReserveAcctVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.CustomerReserveAcctExportServiceImpl;
import com.semple.manager.base.service.ocean.CustomerReserveAcctService;
import com.semple.manager.base.service.ocean.ReserveAcctCalculateService;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @ClassName CustomerReserveAcctController
 * @Description 客户备款账户controller
 * @Author aofaming
 * @Date 2024/7/29 16:07
 * @Version 1.0
 */
@RestController
@RequestMapping("customer/reserve/")
public class CustomerReserveAcctController {


    @Autowired
    private CustomerReserveAcctService customerReserveAcctService;


    @Autowired
    private ReserveAcctCalculateService reserveAcctCalculateService;


    @Autowired
    private CustomerReserveAcctExportServiceImpl customerReserveAcctExportService;


    /***
     * 添加客户备款账户
     * @author aofaming
     * @date 2024/7/29 17:01
       * @param reqVo 
       * @return Result<Integer> 
     */
    @PostMapping("add")
    @PreAuthorize(prems = "customer:reserve:add")
    public Result<Integer> add(@Valid @RequestBody AddCustomerReserveAcctReqVo reqVo) {
        return Result.success(customerReserveAcctService.addCustomerReserveAcct(reqVo));
    }


    /**
     * 更新备款账户名称
     * @param id
     * @param updateCustReserveNameReqVo
     * @return
     */
    @PutMapping("updateName/{id}")
    @PreAuthorize(prems = "customer:reserve:updateName")
    public Result<Integer> updateName(@PathVariable("id") String id,@Valid @RequestBody UpdateCustReserveNameReqVo updateCustReserveNameReqVo) {
        return Result.success(customerReserveAcctService.updateName(id, updateCustReserveNameReqVo.getName()));
    }


    /**
     * 更新备款账户金额
     * @param id
     * @param updateCustReserveAmoutReqVo
     * @return
     */
    @PutMapping("updatAmount/{id}")
    @PreAuthorize(prems = "customer:reserve:updatAmount")
    public Result<Integer> updatAmount(@PathVariable("id") String id, @Valid @RequestBody UpdateCustReserveAmoutReqVo updateCustReserveAmoutReqVo) {
        return Result.success(customerReserveAcctService.updatAmount(id, updateCustReserveAmoutReqVo.getAmount()));
    }

    @PutMapping("updateUsedAdvancesAmount/{id}")
    @PreAuthorize(prems = "customer:reserve:updateUsedAdvancesAmount")
    public Result<Integer> updateUsedAdvancesAmount(@PathVariable("id") String id, @Valid @RequestBody UpdateCustReserveAmoutReqVo updateCustReserveAmoutReqVo) {
        return Result.success(customerReserveAcctService.updateUsedAdvancesAmount(id, updateCustReserveAmoutReqVo.getAmount()));
    }


    /***
     * 查询备款账户列表
     * @author aofaming
     * @date 2024/7/29 17:02
       * @return Result<Page<QueryCustomerReserveAcctListRespVo>> 
     */
    @PostMapping ("queryList")
    @PreAuthorize(prems = "customer:reserve:queryList")
    public Result<Page<QueryCustomerReserveAcctListRespVo>> queryList(@RequestBody QueryCustomerReserveReqVo reqVo,
            @RequestHeader Long corporateId) {
        return Result.success(customerReserveAcctService.queryList(corporateId, reqVo.getPageIndex(), reqVo.getPageSize(), reqVo.getCustId(), reqVo.getReserveAcctName(), reqVo.getMediumId()));
    }


    /***
     * 查询备款账户交易详细列表
     * @author aofaming
     * @date 2024/7/29 17:05
       * @return Result<Page<QueryCustReserveAcctTranDetailRespVo>> 
     */
    @GetMapping("queryTranDetailList")
    @PreAuthorize(prems = "customer:reserve:queryList")
    public Result<Page<QueryCustReserveAcctTranDetailRespVo>> queryTranDetailList(
            @RequestHeader Long corporateId,
            @RequestParam String id,
            @RequestParam(required = false) Integer pageIndex,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String tranType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endTime
    ){
        return Result.success(customerReserveAcctService.queryTranDetailList(id, corporateId, pageIndex, pageSize, tranType, startTime, endTime));
    }


    /***
     * 查询客户的备款账户
     * @author aofaming
     * @date 2024/8/13 16:22
       * @param custId 
       * @return Result<List<CustomerReserveAcct>> 
     */
    @GetMapping("getCustReserveAcct")
    public Result<List<GetCustReserveAcctRespVo>> getCustReserveAcct(@RequestParam("custId") String custId){
        return Result.success(customerReserveAcctService.getCustReserveAcct(custId,null));
    }


    /**
     * @description  根据客户id和业务类型获取备款金额
     * @author longfei
     * @date 2024-11-07 14:00:57
     */
    @GetMapping("findReserveAmount")
    public Result<BigDecimal> getReserveAmount(@RequestParam("custId") String custId,
                                               @RequestParam("businessType") String businessType){
        return Result.success(customerReserveAcctService.getReserveAmount(custId, businessType));
    }

    /***
     * 查询客户的备款账户
     * @author aofaming
     * @date 2024/8/13 16:22
     * @param custId
     * @return Result<List<CustomerReserveAcct>>
     */
    @GetMapping("getCustReserveAcct/{custId}")
    public Result<List<GetCustReserveAcctRespVo>> getCReserveAcct(@PathVariable("custId") String custId){
        return Result.success(customerReserveAcctService.getCustReserveAcct(custId,null));
    }


    @GetMapping("findReserveAcct")
    public Result<GetReserveAcctRespVo> getReserveAcct(@RequestParam("reserveId")String reserveId){
        return Result.success(customerReserveAcctService.getReserveAcct(reserveId));
    }



    @GetMapping("findReserveAcctByRechargeId")
    public Result<GetReserveAcctRespVo> getReserveAcctByRechargeId(@RequestParam("advertiserId") Long advertiserId, @RequestParam Long agentId) {
        return Result.success(customerReserveAcctService.getReserveAcctByRechargeId(advertiserId, agentId));
    }


    @GetMapping("findSecnodReserveAcctByRechargeId")
    public Result<GetReserveAcctRespVo> getSecondReserveAcctByRechargeId(@RequestParam("advertiserId") Long advertiserId, @RequestParam Long agentId) {
        return Result.success(customerReserveAcctService.getSecondReserveAcctByRechargeId(advertiserId, agentId));
    }


    /***
     * 查询客户的备款账户
     * @author aofaming
     * @date 2024/8/29 18:16
       * @param custId 
 * @param businessType 
       * @return Result<List<GetCustReserveAcctRespVo>> 
     */
    @GetMapping("getReserveAcct")
    public Result<List<GetCustReserveAcctRespVo>> getCustReserveAcct(@RequestParam("custId") String custId,@RequestParam("businessType") String businessType){
        return Result.success(customerReserveAcctService.getCustReserveAcct(custId,businessType));
    }


    /***
     * 根据备款账户id备款账户余额
     * @author aofaming
     * @date 2024/8/27 14:13
       * @param id 
       * @return Result<GetReserveAmoutRespVo> 
     */
    @GetMapping("getReserveAmount")
    public Result<GetReserveAmoutRespVo>  getReserveAmount(@RequestParam("id") String id){
        return Result.success(reserveAcctCalculateService.getActualEffectiveAmount(id));
    }


    /***
     * 通过id 增加冻结金额
     * @author aofaming
     * @date 2024/8/27 16:32
       * @param id
     * @param amount
       * @return Result<Integer>
     */
    @GetMapping("updateIncrFrozenAmount")
    public Result<Integer> updateIncrFrozenAmount(@RequestParam("id") String id, @RequestParam("amount") BigDecimal amount) {
        return Result.success(reserveAcctCalculateService.toFrozen(id, amount, null, null, false));
    }


    /***
     * 通过id 减少冻结金额
     * @author aofaming
     * @date 2024/8/27 16:33
       * @param id
     * @param amount
       * @return Result<Integer>
     */
    @GetMapping("updateReduceFrozenAmount")
    public Result<Integer>   updateReduceFrozenAmount(@RequestParam("id") String id,@RequestParam("amount") BigDecimal amount){
        return Result.success(customerReserveAcctService.updateReduceFrozenAmount(id,amount));
    }

    /**
     * 删除资金账户
     * @param id
     * @return
     */
    @DeleteMapping("/remove/{id}")
    @PreAuthorize(prems = "customer:reserve:remove")
    public Result<Boolean> remove(@PathVariable("id") String id) {
        return Result.success(customerReserveAcctService.remove(id));
    }

    /**
     * 分组统计分类金额
     * @param id
     * @param startTime
     * @param endTime
     * @return
     */
    @GetMapping("/groupTranTypeAmount")
    public Result<List<ReserceAcctTranDetailGroupRespVo>> groupTranTypeAmount(@RequestParam String id, @RequestParam(required = false) String startTime, @RequestParam(required = false) String endTime, @RequestParam(required = false) String tranType) {
        return Result.success(customerReserveAcctService.groupTranTypeAmount(id, startTime, endTime, tranType));
    }

    /**
     * 加款逻辑（提供给对公打款邮件监听服务使用）
     * @param id
     * @param amount
     * @param transNo
     * @return
     */
    @GetMapping("/incrTotalAmount")
    public Result<BigDecimal> incrTotalAmount(@RequestParam("id") String id,@RequestParam("amount") BigDecimal amount,
                                              @RequestParam("transNo") String transNo,@RequestParam("tranType") String tranType) {
        return Result.success(reserveAcctCalculateService.incrTotalAmount(id, amount, transNo, tranType).getActualAvailableAmount());
    }



    @PostMapping("/queryEffectiveIds")
    public Result<List<String>> queryEffectiveIds(@RequestBody List<String> ids) {
        List<CustomerReserveAcct> xhsCustomerReserveAcctList = customerReserveAcctService.listByIds(ids);
        if (CollectionUtil.isEmpty(xhsCustomerReserveAcctList)) {
            return Result.success(Collections.EMPTY_LIST);
        }

        List<String> effectiveIds = xhsCustomerReserveAcctList.stream().map(CustomerReserveAcct::getId).collect(Collectors.toList());
        return Result.success(effectiveIds);
    }


    /***
     * 导出对公打款记录
     * @author aofaming
     * @date 2024/8/5 14:38
     * @return Result
     */
    @PostMapping("exportData")
    @PreAuthorize(prems = "customer:reserve:exportData")
    public Result<Boolean> exportData(@RequestBody QueryCustomerReserveReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerReserveAcctExportService.executeExport(reqVo, ExportTypeEnum.CUSTOMER_RESERVE_ACCT_LIST, userId, ExportCustomerReserveAcctVo.class, ExportSourceTypeEnum.OCEAN));
    }

}
