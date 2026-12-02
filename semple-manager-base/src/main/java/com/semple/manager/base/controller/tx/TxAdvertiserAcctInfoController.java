package com.semple.manager.base.controller.tx;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.tx.TxAdvertiserAcctInfo;
import com.semple.manager.base.bean.vo.ExportTxAdvertiserAcctInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.ocean.TxAdvertisingAccountExportServiceImpl;
import com.semple.manager.base.service.tx.TxAdvertiserAcctInfoService;
import com.semple.manager.base.vo.req.ImportAdvertiserExcelReqVo;
import com.semple.manager.base.vo.req.tx.*;
import com.semple.manager.base.vo.resp.GetAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.QueryTxAdvAcctRespVo;
import com.semple.manager.base.vo.resp.tx.TxBatchUpdateSelectRespVo;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;


/**
 * @author feilong
 * @date 2025年08月14日 18:20
 * @description
 */
@RestController
@RequestMapping("/tx/adv/")
public class TxAdvertiserAcctInfoController {
    @Autowired
    private TxAdvertiserAcctInfoService txAdvertiserAcctInfoService;

    @Autowired
    private TxAdvertisingAccountExportServiceImpl txAdvertisingAccountExportService;

    /***
     * 新增广告账户
     * @author feilong
     * @date 2024/7/2 14:54
     * @param reqVo
     * @return Result<Integer>
     */
    @PostMapping("add")
    @PreAuthorize(prems = "tx:adv:add")
    public Result<Boolean> addAdvAcct(@RequestHeader String userId, @RequestHeader Long corporateId,
                                      @RequestBody AddTxAdvAcctReqVo reqVo) {
        return Result.success(txAdvertiserAcctInfoService.addAdvAcct(reqVo, userId, corporateId));
    }

    /**
     * 删除广告账户
     *
     * @param id
     * @return
     */
    @PostMapping("deleteById/{id}")
    @PreAuthorize(prems = "tx:adv:deletebyId")
    public Result<Boolean> delAdvertiserAcctInfo(@RequestHeader String userId, @PathVariable("id") Long id) {
        return Result.success(txAdvertiserAcctInfoService.delAdvertiserAcctInfo(id, userId));
    }

    /***
     * 根据id更新广告账户信息
     * @author feilong
     * @date 2024/7/2 17:54
     * @param reqVo
     * @return Result<Boolean>
     */
    @PostMapping("updateById")
    @PreAuthorize(prems = "tx:adv:updateById")
    public Result<Boolean> updateById(@RequestHeader String userId, @RequestBody @Valid UpdateTxAdvAcctReqVo reqVo) {
        return Result.success(txAdvertiserAcctInfoService.updateById(reqVo, userId));
    }

    /***
     * 查询广告账户列表
     * @author feilong
     * @date 2024/7/2 16:33
     * @param corporateId
     * @param custId
     * @param advertiserName
     * @return Result<Page < QueryTxAdvAcctRespVo>>
     */
    @GetMapping("find/page")
    @PreAuthorize(prems = "tx:adv:queryList")
    public Result<Page<QueryTxAdvAcctRespVo>> queryList(@RequestHeader Long corporateId,
                                                        @RequestParam(value = "custId", required = false)String custId,
                                                        @RequestParam(value = "advertiserName", required = false)String advertiserName,
                                                        @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(txAdvertiserAcctInfoService.findPage(corporateId, custId, advertiserName, pageIndex, pageSize));
    }

    /**
     * 导出广告账户列表
     * @param reqVo
     * @return
     */
    @GetMapping("export/advAcctRecord")
    @PreAuthorize(prems = "tx:adv:export")
    public Result<Boolean> exportCustInfoRecord(QueryTxAdvAcctReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(txAdvertisingAccountExportService.executeExport(reqVo, ExportTypeEnum.ADVERTISING_ACCOUNT_LIST, userId, ExportTxAdvertiserAcctInfoVo.class, ExportSourceTypeEnum.TX));
    }

    /***
     * 导入广告账户
     * @author feilong
     * @date 2024/7/2 16:33
     * @param corporateId
     * @return Result<Page < QueryTxAdvAcctRespVo>>
     */
    @PostMapping("import/excel")
    @PreAuthorize(prems = "tx:adv:import")
    public Result<String> uploadImportExcel(@RequestHeader String userId,
                                            @RequestHeader Long corporateId,
                                            @Valid @RequestBody ImportAdvertiserExcelReqVo reqVo) {
        txAdvertiserAcctInfoService.importExcel(userId, corporateId, reqVo.getFileName());
        return Result.success();
    }

    /***
     * 通过广告账户id 获取广告账户信息
     * @author aofaming
     * @date 2024/8/22 17:58
     * @param advertiserId
     * @return Result<GetAdvertiserInfoRespVo>
     */
    @GetMapping("queryByAdvId")
    public Result<Map<String, GetAdvertiserInfoRespVo>> queryByAdvId(@RequestParam("advertiserIds") List<Long> advertiserIds,
                                                                       @RequestParam("tranType") int tranType,
                                                                       @RequestParam("corporateId") Long corporateId) {
        return Result.success(txAdvertiserAcctInfoService.queryByAdvId(advertiserIds, corporateId, tranType));
    }

    /**
     * 广告账户下拉框
     * @param custId
     * @param agentId
     * @return
     */
    @PreAuthorize(prems = "tx:adv:queryList")
    @GetMapping("querySelectList")
    public Result<List<TxAdvertiserAcctInfo>> querySelectList(@RequestParam String custId, @RequestParam(required = false) Long agentId) {
        return Result.success(txAdvertiserAcctInfoService.querySelectList(custId, agentId));
    }

    @PostMapping("batchUpdateAdvAcct")
    @PreAuthorize(prems = "tx:adv:batchUpdateAdvAcct")
    public Result<Boolean> batchUpdateAdvAcct(@RequestHeader Long corporateId, @RequestHeader String userId, @RequestBody @Valid TxUpdateBatchAdvAcctInfoReqVo reqVo) {
        return Result.success(txAdvertiserAcctInfoService.batchUpdateAdvAcct(corporateId,userId,reqVo));
    }

     /**
       * @author feilong
       * @date 2025/12/25 18:38
       * @description 腾讯批量编辑账户前置查询接口
       */
    @GetMapping("queryAdvList")
    public Result<Page<TxBatchUpdateSelectRespVo>> queryAdvList(@RequestHeader Long corporateId, @Valid TxQueryBatchAdvAcctReqVo reqVo) {
        return Result.success(txAdvertiserAcctInfoService.queryAdvList(corporateId, reqVo));
    }
    /** 仅查询本地有效账户，不触发平台同步或充值校验。 */
    @GetMapping("/findExistingAccountIds")
    public Result<List<String>> findExistingAccountIds(@RequestParam("advertiserIds") List<String> advertiserIds,
                                                      @RequestParam("corporateId") Long corporateId) {
        return Result.success(txAdvertiserAcctInfoService.findExistingAccountIds(advertiserIds, corporateId));
    }

}
