package com.semple.manager.base.controller.ocean;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportAdvertiserAcctInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.AdvertisingAccountExportServiceImpl;
import com.semple.manager.base.service.ocean.AdvertiserAcctInfoService;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.AdvAcctRespVo;
import com.semple.manager.base.vo.resp.AdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.GetAdvInfoRespVo;
import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.QueryAdvAcctRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @ClassName AdvertiserController
 * @Description 广告账户管理
 * @Author aofaming
 * @Date 2024/7/2 12:07
 * @Version 1.0
 */

@RestController
@RequestMapping("/adv/")
public class AdvertiserAcctController {

    @Autowired
    private AdvertiserAcctInfoService advertiserAcctInfoService;

    @Autowired
    private AdvertisingAccountExportServiceImpl advertisingAccountExportService;


    /**
     * 新增广告账户账户主体前置校验
     *
     * @param corporateId
     * @param platformId
     * @param advertiserSubject
     * @return
     */
    @GetMapping("checkAdverSub")
    public Result<Boolean> checkAdverSub(@RequestHeader Long corporateId,
                                         @RequestParam(value = "platformId", required = false) String platformId,
                                         @RequestParam(value = "advertiserSubject", required = false) String advertiserSubject,
                                        @RequestParam(value = "advertiserId", required = false) Long advertiserId) {
        return Result.success(advertiserAcctInfoService.checkAdverSub(corporateId,platformId,advertiserSubject,advertiserId));
    }

    /***
     * 新增广告账户
     * @author aofaming
     * @date 2024/7/2 14:54
     * @param reqVo
     * @return Result<Integer>
     */
    @PostMapping("add")
    @PreAuthorize(prems = "adv:add")
    public Result<Integer> addAdvAcct(@RequestBody AddAdvAcctReqVo reqVo, @RequestHeader Long corporateId) {
        return Result.success(advertiserAcctInfoService.addAdvAcct(reqVo,corporateId));
    }


    /***
     * 查询所有广告账户
     * @author aofaming
     * @date 2024/7/2 14:51

     * @return Result<List < QueryAllAdvAcctVo>>
     */
    @GetMapping("queryAllAdv")
    public Result<List<QueryAllAdvAcctReqVo>> queryAllAdv(@RequestParam(required = false) String platformId, @RequestParam(required = false) Long agentId, @RequestParam(required = false) String custId) {
        return Result.success(advertiserAcctInfoService.queryAllAdv(platformId, agentId, custId));
    }

     /**
       * @author feilong
       * @date 2025/2/5 10:08
       * @param custName 客户名称
       * @return advertiserName 广告账户名称
       * @description
       */
    @GetMapping("acctQuery")
    @PreAuthorize(prems = "adv:acctQuery")
    public Result<Page<QueryAdvAcctRespVo>> acctQuery(
                                                      @RequestHeader(value = "corporateId") Long corporateId,
                                                      @RequestParam(value = "custName", required = false) String custName,
                                                      @RequestParam(value = "advertiserName", required = false) String advertiserName,
                                                      @RequestParam(value = "advertiserSubject", required = false)String advertiserSubject,
                                                      @RequestParam(value = "pageIndex", defaultValue = "1")Integer pageIndex,
                                                      @RequestParam(value = "pageSize", defaultValue = "10")Integer pageSize){

        return Result.success(advertiserAcctInfoService.acctQuery(corporateId,custName, advertiserName, advertiserSubject,pageIndex, pageSize));
    }


    /***
     * 查询广告账户列表
     * @author aofaming
     * @date 2024/7/2 16:33
     * @param reqVo
     * @return Result<Page < QueryAdvAcctRespVo>>
     */
    @GetMapping("queryList")
    @PreAuthorize(prems = "adv:queryList")
    public Result<Page<QueryAdvAcctRespVo>> queryList(@Valid QueryAdvAcctReqVo reqVo, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(advertiserAcctInfoService.queryList(reqVo));
    }

    @GetMapping("queryAdvList")
    public Result<Page<QueryAdvAcctRespVo>> queryAdvList(@RequestHeader Long corporateId, @Valid QueryBatchAdvAcctReqVo reqVo) {
        return Result.success(advertiserAcctInfoService.queryAdvList(corporateId, reqVo));
    }


    /**
     * 导出广告账户列表
     * @param reqVo
     * @return
     */
    @GetMapping("/export/advAcctRecord")
    @PreAuthorize(prems = "adv:export")
    public Result<Boolean> exportCustInfoRecord(@Valid QueryAdvAcctReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(advertisingAccountExportService.executeExport(reqVo, ExportTypeEnum.ADVERTISING_ACCOUNT_LIST, userId, ExportAdvertiserAcctInfoVo.class, ExportSourceTypeEnum.OCEAN));
    }

    /**
     * 删除广告账户
     *
     * @param id
     * @return
     */
    @DeleteMapping("deleteById/{id}")
    @PreAuthorize(prems = "adv:deletebyId")
    public Result<Integer> delAdvertiserAcctInfo(@PathVariable("id") Long id) {
        return Result.success(advertiserAcctInfoService.delAdvertiserAcctInfo(id));
    }

    /***
     * 根据id更新广告账户信息
     * @author aofaming
     * @date 2024/7/2 17:54
     * @param reqVo
     * @return Result<Integer>
     */
    @PutMapping("updateById/{id}")
    @PreAuthorize(prems = "adv:updateById")
    public Result<Integer> updateById(@RequestHeader String userId, @PathVariable("id") Long id, @RequestBody @Valid UpdateAdvAcctInfoReqVo reqVo) {
        reqVo.setId(id);
        return Result.success(advertiserAcctInfoService.updateById(reqVo, userId));
    }
    @PostMapping("batchUpdateAdvAcct")
    @PreAuthorize(prems = "adv:batchUpdateAdvAcct")
    public Result<Boolean> batchUpdateAdvAcct(@RequestHeader Long corporateId, @RequestHeader String userId, @RequestBody @Valid UpdateBatchAdvAcctInfoReqVo reqVo) {
        return Result.success(advertiserAcctInfoService.batchUpdateAdvAcct(corporateId,userId,reqVo));
    }


    /***
     * 广告账户禁用
     * @author aofaming
     * @date 2024/8/16 18:50
     * @param id
     * @return Result<Integer>
     */
    @PutMapping("updateAcctDisable/{id}")
    @PreAuthorize(prems = "adv:updateAcctDisable")
    public Result<Integer> updateAcctStatus(@PathVariable("id") Long id) {
        return Result.success(advertiserAcctInfoService.updateAcctDisable(id));
    }


    /***
     * 广告账户启用
     * @author aofaming
     * @date 2024/8/16 18:50
     * @param id
     * @return Result<Integer>
     */
    @PutMapping("updateAcctEnable/{id}")
    @PreAuthorize(prems = "adv:updateAcctEnable")
    public Result<Integer> updateAcctEnable(@PathVariable("id") Long id) {
        return Result.success(advertiserAcctInfoService.updateAcctEnable(id));
    }

    /***
     * 获取广告账户信息
     * @author aofaming
     * @date 2024/8/16 16:38
     * @param advertiserId
     * @param agentId
     * @param acctTypeId
     * @return Result<GetAdvInfoRespVo>
     */
    @GetMapping("getAdvInfo")
    public Result<GetAdvInfoRespVo> getAdvInfo(@NotNull(message = "广告账户必填！") @RequestParam("advertiserId") Long advertiserId,
                                               @NotNull(message = "代理商必填！") @RequestParam("agentId") Long agentId,
                                               @NotNull(message = "账户类型必填！") @RequestParam("acctTypeId") Long acctTypeId) {
        return Result.success(advertiserAcctInfoService.getAdvInfo(advertiserId, agentId, acctTypeId));
    }


    /***
     * 通过广告账户id 获取广告账户信息
     * @author aofaming
     * @date 2024/8/22 17:58
       * @param advertiserId
       * @return Result<GetAdvertiserInfoRespVo>
     */
    @GetMapping("queryByAdvId")
    public Result<Map<String,GetAdvertiserInfoRespVo>> queryByAdvId(@RequestParam("advertiserIds") List<Long> advertiserIds,@RequestParam("corporateId") Long corporateId, @RequestParam("tranType") int tranType) {
        return Result.success(advertiserAcctInfoService.queryByAdvId(advertiserIds,corporateId,tranType));
    }


    @GetMapping("getByAdvId")
    public Result<AdvertiserInfoRespVo> getByAdvId(@RequestParam("advertiserId") Long advertiserId, @RequestHeader Long corporateId) {
        return Result.success(advertiserAcctInfoService.getByAdvId(advertiserId,corporateId));
    }

    @PostMapping("import/excel")
    @PreAuthorize(prems = "adv:import")
    public Result<String> uploadImportExcel(@RequestHeader String userId,
                                      @RequestHeader Long corporateId,
                                      @Valid @RequestBody ImportAdvertiserExcelReqVo reqVo) {
        advertiserAcctInfoService.importExcel(userId, corporateId, reqVo.getFileName(), reqVo.getAgentType());
        return Result.success();
    }
    
    @PostMapping("upload/import/excel")
    public Result<String> importExcel(@RequestParam("file") MultipartFile file){
        String fileName = advertiserAcctInfoService.uploadImportExcel(file);
        return Result.success(fileName);
    }


    /****
     * 查询广告账户列表
     * @param pageIndex
     * @param pageSize
     * @param acctTypeId
     * @param systemTagId
     * @param filterParam
     * @param corporateId
     * @return
     */

    @GetMapping("queryAdvAcct")
    public Result<List<AdvAcctRespVo>> queryAdvAcct(
                                                    @RequestParam(value = "acctTypeId",required = false)Long acctTypeId,
                                                    @RequestParam(value = "systemTagId",required = false) Long systemTagId,
                                                    @RequestParam(value = "agentId",required = false) Long agentId,
                                                    @RequestParam(value = "filterParam",required = false) String filterParam,
                                                    @NotEmpty(message = "所属客户必填！") @RequestParam(value = "custId") String custId){
        return Result.success(advertiserAcctInfoService.queryAdvAcct(acctTypeId, systemTagId,agentId, filterParam,custId));
    }




    /***
     * 查询客户账户列表 包括（小红书，腾讯）
     * @param pageIndex
     * @param pageSize
     * @param acctTypeId
     * @param systemTagId
     * @param filterParam
     * @param corporateId
     * @return
     */
    @GetMapping("queryCustAcct")
    public Result<List<AdvAcctRespVo>> queryCustAcct(@RequestParam(value = "acctTypeId",required = false)Long acctTypeId,
                                                     @RequestParam(value = "systemTagId",required = false) Long systemTagId,
                                                     @RequestParam(value = "agentId",required = false) Long agentId,
                                                     @RequestParam(value = "filterParam",required = false) String filterParam,
                                                     @NotEmpty(message = "所属客户必填！") @RequestParam(value = "custId") String custId){
        return Result.success(advertiserAcctInfoService.queryCustAcct(acctTypeId, systemTagId,agentId, filterParam,custId));
    }

     /**
       * @author feilong
       * @date 2025/8/26 18:02
      * @return null
       * @description 同步巨量广告账户状态
       */
    @GetMapping("/syncOceanAdvertiserStatus")
    public Result<String> syncOceanAdvertiserStatus() {
        advertiserAcctInfoService.syncOceanAdvertiserStatus();
        return Result.success();
    }

    @GetMapping("/updateAdvIndustryClassInfo")
    public Result<String> updateAdvIndustryClassInfo() {
        advertiserAcctInfoService.updateAdvIndustryClassInfo();
        return Result.success();
    }

    /****
     * 广告账户转户
     * @param reqVo
     * @return
     */
    @PostMapping("updateAgent")
    @PreAuthorize(prems = "adv:updateAgent")
    public Result  updateAgent(@RequestBody @Valid AdvAcctUpdateAgentReqVo reqVo,@RequestHeader Long corporateId) {
        advertiserAcctInfoService.updateAgent(reqVo,corporateId);
        return Result.success();
    }



    /***
     * 批量广告账户转户
     * @param reqVo
     * @return
     */
    @PostMapping("batchUpdateAgent")
    @PreAuthorize(prems = "adv:batchUpdateAgent")
    public Result  batchUpdateAgent(@RequestBody BatchUpdateAdvAgentReqVo reqVo,@RequestHeader Long corporateId) {
        advertiserAcctInfoService.batchUpdateAgent(reqVo,corporateId);
        return Result.success();
    }

    @GetMapping("queryAdvByCustResponsId")
    public Result<List<QueryAllAdvAcctReqVo>> queryAdvByCustResponsId(@RequestHeader("userId") String userId,
                                                                      @RequestParam(value = "acctTypeId",required = false) Long acctTypeId,
                                                                      @RequestParam(value = "advertiserId",required = false) String advertiserId){
        return Result.success(advertiserAcctInfoService.queryAdvByCustResponsId(userId,acctTypeId,advertiserId));
    }

    /** 仅查询本地有效账户，不触发平台同步或充值校验。 */
    @GetMapping("/findExistingAccountIds")
    public Result<List<String>> findExistingAccountIds(@RequestParam("advertiserIds") List<String> advertiserIds,
                                                      @RequestParam("corporateId") Long corporateId) {
        return Result.success(advertiserAcctInfoService.findExistingAccountIds(advertiserIds, corporateId));
    }

}
