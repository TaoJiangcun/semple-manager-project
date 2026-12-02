package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.constants.BaseConstant;
import com.semple.manager.base.service.ocean.CustomerPayAcctService;
import com.semple.manager.base.vo.req.AddCustomerPayAcctReqVo;
import com.semple.manager.base.vo.req.QueryBySubjectNamesReqVo;
import com.semple.manager.base.vo.req.QueryCustomerPayAcctListReqVo;
import com.semple.manager.base.vo.req.UpdateCustomerPayAcctReqVo;
import com.semple.manager.base.vo.resp.GetPayAcctRespVo;
import com.semple.manager.base.vo.resp.QueryAllPayAcctRespVo;
import com.semple.manager.base.vo.resp.QueryCustPayAcctListRespVo;
import com.semple.manager.base.vo.resp.QueryPayAcctRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @ClassName CustomerPayAcctController
 * @Description 客户打款账户 controller
 * @Author aofaming
 * @Date 2024/7/26 17:04
 * @Version 1.0
 */
@RestController
@RequestMapping("customer/payAcct/")
public class CustomerPayAcctController {



    @Autowired
    private CustomerPayAcctService customerPayAcctService;



    /***
     * 添加打款账户
     * @author aofaming
     * @date 2024/7/26 17:07
       * @param reqVo 
       * @return Result<Integer> 
     */
    @PostMapping("add")
    @PreAuthorize(prems = "customer:payAcct:add")
    public Result<Integer> add(@Valid @RequestBody AddCustomerPayAcctReqVo reqVo){
        return Result.success(customerPayAcctService.add(reqVo));
    }


    /***
     * 更新打款账户
     * @author aofaming
     * @date 2024/7/26 17:12
       * @param reqVo
       * @return Result<Integer>
     */
    @PutMapping("update/{id}")
    @PreAuthorize(prems = "customer:payAcct:update")
    public Result<Integer> update(@PathVariable("id") Long id ,@Valid @RequestBody UpdateCustomerPayAcctReqVo reqVo){
        return Result.success(customerPayAcctService.update(id,reqVo));
    }



    /***
     * 删除打款账户
     * @author aofaming
     * @date 2024/7/26 17:15
       * @param id
       * @return Result<Integer>
     */
    @DeleteMapping("delete/{id}")
    @PreAuthorize(prems = "customer:payAcct:delete")
    public Result<Integer> delete(@PathVariable("id") Long id){
        return Result.success(customerPayAcctService.delete(id));
    }


    /***
     * 查询打款账户列表
     * @author aofaming
     * @date 2024/7/26 17:26
       * @param reqVo 
       * @return Result<Page<QueryCustPayAcctListRespVo>> 
     */
    @PostMapping("queryList")
    @PreAuthorize(prems = "customer:payAcct:queryList")
    public Result<Page<QueryCustPayAcctListRespVo>>  queryList(@Valid @RequestBody QueryCustomerPayAcctListReqVo reqVo){
        return Result.success(customerPayAcctService.queryList(reqVo));
    }


    @GetMapping("queryAll/{id}")
    @SelectionScope(prems = "customer:payAcct:queryList")
    public Result<List<QueryAllPayAcctRespVo>>  queryAll(@PathVariable(value = "id",required = false) String custId,
                                                         @RequestParam(value = "businessType", required = false) String businessType){
        return Result.success(customerPayAcctService.queryAll(custId,businessType));
    }


    @GetMapping("queryPayAcct")
    @SelectionScope(prems = "customer:payAcct:queryList")
    public Result<List<QueryPayAcctRespVo>>  queryPayAcct(){
        return Result.success(customerPayAcctService.queryPayAcct(null,null));
    }


    @GetMapping("queryPrivateAcct")
    @SelectionScope(prems = "customer:payAcct:queryList")
    public Result<List<QueryAllPayAcctRespVo>> queryPrivateAcct(@RequestParam(value = "custId",required = false) String custId){
        return Result.success(customerPayAcctService.queryAll(custId, BaseConstant.BUSINESS_TYPE_CONSUMER));
    }


    @GetMapping("queryBusinss")
    @SelectionScope(prems = "customer:payAcct:queryList")
    public Result<List<QueryAllPayAcctRespVo>>  queryBusinss(@RequestParam(value = "id",required = false) String custId,@RequestParam(value = "businessType",required = false)String businessType){
        return Result.success(customerPayAcctService.queryBusinss(custId,businessType));
    }


    /***
     * 根据主体名称查询打款账户
     * @author aofaming
     * @date 2024/8/8 11:16
     * @param list 主体名称列表
     * @return Result<Map<String, GetPayAcctRespVo>>
     */
    @PostMapping("queryBySubjectNames")
    public Result<Map<String, GetPayAcctRespVo>> queryBySubjectNames(@RequestBody QueryBySubjectNamesReqVo reqVo) {
        return Result.success(customerPayAcctService.queryBySubjectNames(reqVo));
    }
}
