package com.semple.manager.base.controller.xhs;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.common.redis.util.RedisUtils;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.vo.ExportXhsAdvertiserAcctInfoRecordVo;
import com.semple.manager.base.bean.xhs.XhsAdvertiserAcctInfo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.export.service.xhs.XhsAdvertiserAcctInfoRecordExportServiceImpl;
import com.semple.manager.base.service.xhs.XhsAdvertiserAcctInfoService;
import com.semple.manager.base.vo.req.ImportAdvertiserExcelReqVo;
import com.semple.manager.base.vo.req.xhs.AddXhsAdvertiserAcctInfo;
import com.semple.manager.base.vo.req.xhs.XhsAdvertiserAcctInfoPageReqVo;
import com.semple.manager.base.vo.resp.xhs.GetXhsAdvertiserInfoRespVo;
import com.semple.manager.base.vo.resp.xhs.QueryXhsAdvertiserAcctInfoRespVo;
import com.semple.manager.utils.constant.RedisKeyConstant;
import com.semple.manager.utils.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 * @author feilong
 * @date 2025年03月18日 18:07
 * @description
 */
@RestController
@RequestMapping("/xhs/advertiserAcctInfo")
public class XhsAdvertiserAcctInfoController {
    @Autowired
    private XhsAdvertiserAcctInfoService xhsAdvertiserAcctInfoService;

    @Autowired
    private XhsAdvertiserAcctInfoRecordExportServiceImpl xhsAdvertiserAcctInfoRecordExportService;

    @Autowired
    private RedisUtils redisUtils;

    @PostMapping("/add")
    @PreAuthorize(prems = "xhs:adv:add")
    public Result<Boolean> addXhsAdvertiserAcctInfo(@RequestHeader("userId") String userId, @Valid @RequestBody AddXhsAdvertiserAcctInfo addXhsAdvertiserAcctInfo) {
        return Result.success(xhsAdvertiserAcctInfoService.addXhsAdvertiserAcctInfo(userId, addXhsAdvertiserAcctInfo));
    }

    @DeleteMapping("/deleteById/{id}")
    @PreAuthorize(prems = "xhs:adv:deletebyId")
    public Result<Boolean> delAdvertiserAcctInfo(@PathVariable("id") String id, @RequestHeader("userId") String userId) {
        return Result.success(xhsAdvertiserAcctInfoService.deletedById(id, userId));
    }

    @PostMapping("/disable/{id}")
    @PreAuthorize(prems = "xhs:adv:disable")
    public Result<Boolean> disableAdvertiserAcctInfo(@PathVariable("id") String id, @RequestHeader("userId") String userId) {
        return Result.success(xhsAdvertiserAcctInfoService.updateStatus(id, 0,userId));
    }

    @PostMapping("/enable/{id}")
    @PreAuthorize(prems = "xhs:adv:enable")
    public Result<Boolean> enableAdvertiserAcctInfo(@PathVariable("id") String id, @RequestHeader("userId") String userId) {
        return Result.success(xhsAdvertiserAcctInfoService.updateStatus(id, 1,userId));
    }

    @PostMapping("/updateById")
    @PreAuthorize(prems = "xhs:adv:updateById")
    public Result<Boolean> updateById(@RequestHeader("userId") String userId, @RequestBody @Valid XhsAdvertiserAcctInfo xhsAdvertiserAcctInfo) {
        return Result.success(xhsAdvertiserAcctInfoService.updateXhsAdvertiserAcctInfo(userId, xhsAdvertiserAcctInfo));
    }

    @GetMapping("/find/page")
    @PreAuthorize(prems = "xhs:adv:queryList")
    public Result<Page<QueryXhsAdvertiserAcctInfoRespVo>> findPage(XhsAdvertiserAcctInfoPageReqVo param, @RequestHeader Long corporateId) {
        param.setCorporateId(corporateId);
        return Result.success(xhsAdvertiserAcctInfoService.findPage(param));
    }

    /**
     * 导出
     * @param reqVo
     * @param userId
     * @return
     */
    @GetMapping("/export")
    @PreAuthorize(prems = "xhs:adv:queryList")
    public Result<Boolean> exportData(XhsAdvertiserAcctInfoPageReqVo reqVo, @RequestHeader String userId, @RequestHeader Long corporateId) {
        reqVo.setCorporateId(corporateId);
        return Result.success(xhsAdvertiserAcctInfoRecordExportService.executeExport(reqVo, ExportTypeEnum.ADVERTISING_ACCOUNT_LIST, userId, ExportXhsAdvertiserAcctInfoRecordVo.class, ExportSourceTypeEnum.RED));
    }


    @PostMapping("/upload/import/excel")
    @PreAuthorize(prems = "xhs:adv:import")
    public Result<String> importExcel(@RequestParam("file") MultipartFile file){
        return Result.success(xhsAdvertiserAcctInfoService.uploadImportExcel(file));
    }

    @PostMapping("/import/excel")
    @PreAuthorize(prems = "xhs:adv:import")
    public Result<String> uploadImportExcel(@RequestHeader String userId,
                                            @RequestHeader Long corporateId,
                                            @Valid @RequestBody ImportAdvertiserExcelReqVo reqVo) {
        if (redisUtils.exists(String.format(RedisKeyConstant.IMPORT_XHS_ADVERTISER_ACCT_LOCK_KEY, userId))){
            return Result.error("前一条任务还在导入中，请完成后上传");
        }
        xhsAdvertiserAcctInfoService.importExcel(userId, corporateId, reqVo.getFileName());
        return Result.success();
    }

    @GetMapping("/find/subAdvertiserId")
    public Result<QueryXhsAdvertiserAcctInfoRespVo> findBySubAdvertiserId(@NotBlank(message = "子账户Id不能为空") @RequestParam("subAdvertiserId") String subAdvertiserId) {
        return Result.success(xhsAdvertiserAcctInfoService.findBySubAdvertiserId(subAdvertiserId));
    }

    /**
     * 通过投放账户id 获取广告账户信息
     * @param campaignAccountIds
     * @return
     */
    @PostMapping("queryByCampaignAccountId")
    public Result<Map<String, GetXhsAdvertiserInfoRespVo>> queryByCampaignAccountId(@RequestBody List<String> campaignAccountIds) {
        return Result.success(xhsAdvertiserAcctInfoService.queryByCampaignAccountId(campaignAccountIds));
    }


    @PostMapping("queryBySubAdvertiserId")
    public Result<Map<String, GetXhsAdvertiserInfoRespVo>> queryBySubAdvertiserId(@RequestBody List<String> subAdvertiserIds) {
        return Result.success(xhsAdvertiserAcctInfoService.queryBySubAdvertiserId(subAdvertiserIds));
    }

    /**
     * 根据子账户id获取广告账户信息
     * @param subAdvertiserId
     * @return
     */
    @GetMapping("getByAdvId")
    public Result<GetXhsAdvertiserInfoRespVo> getByAdvId(@RequestParam("subAdvertiserId") String subAdvertiserId) {
        return Result.success(xhsAdvertiserAcctInfoService.getByAdvId(subAdvertiserId));
    }

    /**
     * 广告账户下拉框
     * @param custId
     * @param agentId
     * @return
     */
    @PreAuthorize(prems = "xhs:adv:queryList")
    @GetMapping("querySelectList")
    public Result<List<QueryXhsAdvertiserAcctInfoRespVo>> querySelectList(@RequestParam String custId, @RequestParam(required = false) Long agentId) {
        return Result.success(xhsAdvertiserAcctInfoService.querySelectList(custId, agentId));
    }

}
