package com.semple.manager.base.controller.ocean;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.annotation.SelectionScope;
import com.semple.manager.base.bean.vo.ExportCustomerInfoVo;
import com.semple.manager.base.bean.xhs.XhsCustPaySetting;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.export.service.ocean.CustomerInfoExportServiceImpl;
import com.semple.manager.base.mapper.xhs.XhsCustPaySettingMapper;
import com.semple.manager.base.service.ocean.CustomerInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.AddCustomerInfoReqVo;
import com.semple.manager.base.vo.req.BatchUpdateCustomerInfoReqVo;
import com.semple.manager.base.vo.req.FeishuSelectReqVo;
import com.semple.manager.base.vo.req.QueryCustomerInfoPageReqVo;
import com.semple.manager.base.vo.resp.CustomerInfoRespVo;
import com.semple.manager.base.vo.resp.GetCustByGroupIdRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerInfoSelectRespVo;
import com.semple.manager.base.vo.resp.QueryCustomerTypeGroupCountRespVo;
import com.semple.manager.base.vo.resp.xhs.XhsCustPaySettingRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className CustomerInfoController
 * @date 2024/6/28
 * @description TODO
 */

@RestController
@RequestMapping("customerInfo")
public class CustomerInfoController {
    @Autowired
    private CustomerInfoService customerInfoService;

    @Autowired
    private CustomerInfoExportServiceImpl customerInfoExportServiceImpl;

    @Autowired
    private XhsCustPaySettingMapper xhsCustPaySettingMapper;

    /**
     * @param addCustomerInfoReqVo
     * @return * @return {@link Result<CustomerInfoRespVo> }
     * @author feilong
     * @description //新增客户信息
     * @date 2024/7/1 下午7:29
     **/
    @PostMapping
    @PreAuthorize(prems = "customerInfo:insert")
    public Result<String> insert(
            @RequestHeader Long corporateId,
            @RequestHeader String userId,
            @Valid @RequestBody AddCustomerInfoReqVo addCustomerInfoReqVo
    ) {
        if (!customerInfoService.insertCustomerInfo(corporateId, userId, addCustomerInfoReqVo)) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        return Result.success("添加成功");
    }

    /**
     * @param id
     * @param addCustomerInfoReqVo
     * @return * @return {@link Result< String> }
     * @author feilong
     * @description //修改客户信息
     * @date 2024/7/1 下午7:29
     **/
    @PutMapping("{id}")
    @PreAuthorize(prems = "customerInfo:update")
    public Result<String> update(
            @RequestHeader Long corporateId,
            @RequestHeader String userId,
            @PathVariable("id") String id,
            @Valid @RequestBody AddCustomerInfoReqVo addCustomerInfoReqVo) {
        if (!customerInfoService.updateCustomerInfo(corporateId, userId, id, addCustomerInfoReqVo)) {
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("更新成功");
    }

    /***
     * @author feilong
     * @description // 获取客户详情
     * @date 2024/7/10 上午10:57
     * @param id
     * @return * @return {@link Result<CustomerInfoRespVo> }
     **/
    @GetMapping("{id}")
    @SelectionScope(prems = "customerInfo:find")
    public Result<CustomerInfoRespVo> findOneById(@PathVariable("id") String id) {
        return Result.success(customerInfoService.findOneById(id));
    }

    @PostMapping("/group/count")
    @PreAuthorize(prems = "customerInfo:find")
    public Result<List<QueryCustomerTypeGroupCountRespVo>> groupCount(
            @RequestHeader Long corporateId,
            @RequestBody QueryCustomerInfoPageReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerInfoService.findCustTypeGroupCount(reqVo));
    }

    /**
     * @param custName        客户名称
     * @param custTypeCode    客户类型code
     * @param paymentTypeCode 打款类型id
     * @param mediumId        媒介id
     * @param agentId         代理商id
     * @param startTime       开始时间
     * @param endTime         结束时间
     * @return * @return {@link Result<Page<CustomerInfoRespVo>> }
     * @author feilong
     * @description //条件查询所有客户信息
     * @date 2024/7/10 上午10:40
     **/
    @PostMapping( "/findAll")
    @PreAuthorize(prems = "customerInfo:find")
    public Result<Page<CustomerInfoRespVo>> findAll(
            @RequestHeader Long corporateId,
            @RequestBody QueryCustomerInfoPageReqVo reqVo
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerInfoService.findAll(reqVo));
    }


    /**
     * 删除客户列表
     *
     * @param id
     * @return
     */
    @DeleteMapping("deleteById/{id}")
    @PreAuthorize(prems = "customerInfo:deletebyId")
    public Result<Integer> delCustomerInfo(@PathVariable("id") String id) {
        return Result.success(customerInfoService.delCustomerInfo(id));
    }

    @PostMapping("/export/custInfoRecord")
    @PreAuthorize(prems = "customerInfo:export")
    public Result<Boolean> exportCustInfoRecord(@RequestHeader Long corporateId, @RequestHeader String userId, @RequestBody QueryCustomerInfoPageReqVo reqVo) {
        reqVo.setCorporateId(corporateId);
        return Result.success(customerInfoExportServiceImpl.executeExport(reqVo, ExportTypeEnum.CUSTOMER_LIST, userId, ExportCustomerInfoVo.class, ExportSourceTypeEnum.OCEAN));
    }


    @GetMapping("/find/select")
    @PreAuthorize(prems = "customerInfo:find")
    public Result<List<QueryCustomerInfoSelectRespVo>> findSelect(
            @RequestHeader Long corporateId,
            @RequestParam(value = "platformId", required = false) String platformId,
            @RequestParam(required = false) String tag
    ) {
        return Result.success(customerInfoService.findSelect(corporateId, platformId, 1, tag));
    }

    @GetMapping("/find/select1")
    @PreAuthorize(prems = "customerInfo:find")
    public Result<List<QueryCustomerInfoSelectRespVo>> findSelect1(
            @RequestHeader Long corporateId,
            @RequestParam(value = "platformId", required = false) String platformId,
            @RequestParam(required = false) String tag
    ) {
        return Result.success(customerInfoService.findSelect(corporateId, platformId, 2, tag));
    }



    /***
     * 通过群id 获取群绑定的客户
     * @author aofaming
     * @date 2024/8/22 16:29
     * @param groupId
     * @param messagePlatformCode
     * @return Result<GetCustByGroupIdRespVo>
     */
    @GetMapping("/queryCustByGroupId")
    public Result<GetCustByGroupIdRespVo> queryCustByGroupId(@RequestParam("groupId") String groupId, @RequestParam("messagePlatformCode") String messagePlatformCode) {
        return Result.success(customerInfoService.queryCustByGroupId(groupId, messagePlatformCode));
    }

    /**
     * 导入客户信息
     * @param userId
     * @param corporateId
     * @param fileUrl
     */
    @GetMapping("/importExcel")
    @PreAuthorize(prems = "customerInfo:export")
    public Result<String> importExcel(@RequestHeader String userId,
                                      @RequestHeader Long corporateId,
                                      @RequestParam String fileUrl) {
        customerInfoService.importExcel(userId, corporateId, fileUrl);
        return Result.success();
    }

    /**
     * 批量编辑
     * @param reqVo
     * @return
     */
    @PostMapping("/batchUpdateInfo")
    @PreAuthorize(prems = "customerInfo:batchUpdateInfo")
    public Result<Boolean> batchUpdateInfo(@Valid @RequestBody BatchUpdateCustomerInfoReqVo reqVo) {
        return Result.success(customerInfoService.batchUpdateInfo(reqVo));
    }

    @PostMapping("/getCustInfoByCorporateId/{corporateId}")
    public Map<String, Object> getCustInfoByCorporateId(@PathVariable("corporateId") Long corporateId, @RequestBody FeishuSelectReqVo feishuSelectReqVo) {
        return customerInfoService.getCustInfoByCorporateId(corporateId, feishuSelectReqVo);
    }

    /**
     * 配置小红书支付用户配置
     * @param custIds
     * @return
     */
    @PostMapping("/buildXhsPayUser")
    @PreAuthorize(prems = "customerInfo:buildXhsPayUser")
    public Result<Boolean> buildXhsPayUser(@RequestBody List<String> custIds, @RequestHeader("userId") String userId) {
        if (CollectionUtil.isEmpty(custIds)) {
            return Result.error("参数不可为空");
        }
        custIds = custIds.stream().distinct().collect(Collectors.toList());
        return Result.success(customerInfoService.buildXhsPayUser(custIds, userId));
    }

    /**
     * 小红书支付用户配置列表
     * @param corporateId
     * @return
     */
    @GetMapping("/findXhsPayUserList")
    @PreAuthorize(prems = "customerInfo:findXhsPayUserList")
    public Result<Page<XhsCustPaySettingRespVo>> findXhsPayUserList(@RequestHeader("corporateId") Long corporateId, Integer pageIndex, Integer pageSize) {
        return Result.success(customerInfoService.findXhsPayUserList(corporateId, pageIndex, pageSize));
    }

    /**
     * 删除小红书支付用户配置
     * @param id
     * @return
     */
    @DeleteMapping("/removeXhsPayUserSetting/{id}")
    @PreAuthorize(prems = "customerInfo:removeXhsPayUserSetting")
    public Result removeXhsPayUserSetting(@PathVariable("id") String id){
        xhsCustPaySettingMapper.deleteById(id);
        return Result.success();
    }


    /**
     * 查询客服是否配置小红书支付
     * @param custId
     * @return
     */
    @GetMapping("/queryXhsPayUserSettingByCustId")
    public Result<Boolean> queryXhsPayUserSettingByCustId(@RequestParam String custId) {
        XhsCustPaySetting xhsCustPaySetting = xhsCustPaySettingMapper.selectOne(new LambdaQueryWrapper<XhsCustPaySetting>().eq(XhsCustPaySetting::getCustId, custId));
        return Result.success(xhsCustPaySetting != null ? true : false);
    }
}
