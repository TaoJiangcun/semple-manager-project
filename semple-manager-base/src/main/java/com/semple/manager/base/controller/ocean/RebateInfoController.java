package com.semple.manager.base.controller.ocean;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.semple.manager.base.annotation.PreAuthorize;
import com.semple.manager.base.bean.ocean.AdvertiserAcctInfo;
import com.semple.manager.base.bean.vo.ExportHistoryRebateInfoRecordVo;
import com.semple.manager.base.bean.vo.ExportRebateInfoVo;
import com.semple.manager.base.enums.ExportSourceTypeEnum;
import com.semple.manager.base.enums.ExportTypeEnum;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.export.service.ocean.HistoryRebateInfoExportServiceImpl;
import com.semple.manager.base.export.service.ocean.RebateInfoExportServiceImpl;
import com.semple.manager.base.mapper.ocean.AdvertiserAcctInfoMapper;
import com.semple.manager.base.service.ocean.RebateInfoService;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.QueryHistoryRebateInfoExportReqVo;
import com.semple.manager.base.vo.req.QueryRebateInfoReqVo;
import com.semple.manager.base.vo.req.QueryRebateInforReqVo;
import com.semple.manager.base.vo.resp.GetRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryHistoryRebateInfoRespVo;
import com.semple.manager.base.vo.resp.QueryRebateEffectiveStatusCountRespVo;
import com.semple.manager.base.vo.resp.RebateInfoRespVo;
import com.semple.manager.utils.util.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * packageName com.semple.manager.base.controller
 *
 * @author feilong
 * @version JDK 8
 * @className RebateInfoController
 * @date 2024/7/3
 * @description 返点信息
 */
@RestController
@RequestMapping("/rebateInfo")
public class RebateInfoController {

    @Autowired
    private RebateInfoService rebateInfoService;

    @Autowired
    private HistoryRebateInfoExportServiceImpl historyRebateInfoExportService;

    @Autowired
    private RebateInfoExportServiceImpl rebateInfoExportService;

    @Autowired
    private AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    /**
     * @param id
     * @return * @return {@link Result<String> }
     * @author feilong
     * @description //删除返点信息
     * @date 2024/7/3 下午3:47
     **/
    @DeleteMapping("/{id}")
    @PreAuthorize(prems = "rebateInfo:delete")
    public Result<String> delete(@PathVariable("id") Long id, @RequestHeader("userId") String userId) {
        if (!rebateInfoService.delete(id, userId)) {
            throw new BaseServiceException(ExceptionEnum.DELETE_ERROR);
        }
        return Result.success("删除成功");
    }

    @PostMapping("/updateEffectiveStatusById")
    public Result<String> updateEffectiveStatusById(@RequestParam("id") Long id) {
        if (!rebateInfoService.updateEffectiveStatusById(id)) {
            throw new BaseServiceException(ExceptionEnum.UPDATE_ERROR);
        }
        return Result.success("更新成功");
    }

    @GetMapping("/findDeleteRebateLinkAdvertiser/{id}")
    @PreAuthorize(prems = "rebateInfo:find")
    public Result<List<Long>> findDeleteRebateLinkAdvertiser(@PathVariable("id") Long id) {
        return Result.success(rebateInfoService.findDeleteRebateLinkAdvertiser(id));
    }

    /**
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Result<List<RebateInfoRespVo>> }
     * @author feilong
     * @description //分页查询所有返点信息
     * @date 2024/7/4 下午2:30
     **/
    @PostMapping("/findPage")
    @PreAuthorize(prems = "rebateInfo:find")
    public Result<Page<RebateInfoRespVo>> find(
            @RequestBody @Valid QueryRebateInforReqVo reqVo, @RequestHeader Long corporateId
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success(rebateInfoService.findAll(reqVo));
    }


    /**
     * @param pageIndex
     * @param pageSize
     * @return * @return {@link Result<List<RebateInfoRespVo>> }
     * @author feilong
     * @description //分页查询所有返点信息
     * @date 2024/7/4 下午2:30
     **/
    @PostMapping("/exportData")
    @PreAuthorize(prems = "rebateInfo:exportData")
    public Result<Boolean> exportData(
            @RequestBody @Valid QueryRebateInforReqVo reqVo,@RequestHeader String userId, @RequestHeader Long corporateId
    ) {
        reqVo.setCorporateId(corporateId);
        return Result.success(rebateInfoExportService.executeExport(reqVo, ExportTypeEnum.REBATE_INFO_LIST, userId, ExportRebateInfoVo.class, ExportSourceTypeEnum.OCEAN));
    }

    @GetMapping("/find/findGroupByEffectiveStatusCount")
    @PreAuthorize(prems = "rebateInfo:find")
    public Result<List<QueryRebateEffectiveStatusCountRespVo>> findGroupByEffectiveStatusCount( @RequestHeader Long corporateId,@RequestParam(value = "custId", required = false) Long custId,@RequestParam(value = "rePointId", required = false) String rePointId) {
        return Result.success(rebateInfoService.findGroupByEffectiveStatusCount(corporateId,custId,rePointId));
    }

    @GetMapping("/findUpdateRebate")
    @PreAuthorize(prems = "rebateInfo:find")
    public Result<List<RebateInfoRespVo>> findUpdateRebate(
            @RequestHeader Long corporateId,
            @RequestParam(value = "agentId", required = false) Long agentId, @RequestParam(value = "acctTypeId", required = false) Long acctTypeId,@RequestParam(value = "industryClassId", required = false) Long acctTypeRuleId,
            @RequestParam(value = "industryClassId", required = false) Long industryClassId, @RequestParam(value = "systemTagId", required = false) Long systemTagId,
            @RequestParam(value = "publicPolicy", required = false) BigDecimal publicPolicy, @RequestParam(value = "publicPolicyWhere", required = false) String publicPolicyWhere,
            @RequestParam(value = "privatePolicy", required = false) BigDecimal privatePolicy, @RequestParam(value = "privatePolicyWhere", required = false) String privatePolicyWhere,
            @RequestParam(value = "id", required = false) String id, @RequestParam(value = "custId",required = false) String custId) {
        return Result.success(rebateInfoService.findUpdateRebate(corporateId, agentId, acctTypeId, acctTypeRuleId, industryClassId, systemTagId, publicPolicy, publicPolicyWhere, privatePolicy, privatePolicyWhere, id, custId));
    }


    /***
     * 通过广告账户id 获取返点
     * @author aofaming
     * @date 2024/8/23 15:39
     * @param queryRebateInfoReqVo
     * @return Result<GetRebateInfoRespVo>
     */
    @PostMapping("/getRebateInfo")
    public Result<Map<String,GetRebateInfoRespVo>> getRebateInfo(@RequestBody List<QueryRebateInfoReqVo> queryRebateInfoList) {
        return Result.success(rebateInfoService.queryRebateInfo(queryRebateInfoList));
    }

     /**
       * @author feilong
       * @date 2025/6/24 14:40
       * @description 查询广告账户历史返点信息
       */
    @PostMapping("/queryHistoryRebateInfo")
    @PreAuthorize(prems = "rebateInfo:queryHistoryRebateInfo")
    public Result<Page<QueryHistoryRebateInfoRespVo>> queryHistoryRebateInfo(@RequestHeader Long corporateId, @RequestBody QueryHistoryRebateInfoExportReqVo param) {
        param.setCorporateId(corporateId);
        return Result.success(rebateInfoService.queryHistoryRebateInfo(param));
    }

    @PostMapping("/export/queryHistoryRebateInfo")
    @PreAuthorize(prems = "rebateInfo:export")
    public Result<Boolean> exportCustInfoRecord(@RequestHeader Long corporateId, @RequestHeader String userId, @RequestBody QueryHistoryRebateInfoExportReqVo param) {
        param.setCorporateId(corporateId);

        if (param.getQueryType() == 2 && org.apache.commons.lang3.StringUtils.isBlank(param.getCustId()) && param.getAgentId() == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "筛选账户时，客户和代理商必须选一个");
        }
        if (param.getQueryType() == 3) {
            if (org.apache.commons.lang3.StringUtils.isBlank(param.getAdvertiserIdStr())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "指定客户时，不可输入为空");
            }
            //换行符切割
            List<Long> advertiserIdList = Arrays.stream(param.getAdvertiserIdStr().split("\\r?\\n"))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .map(Long::valueOf)
                    .collect(Collectors.toList());
            param.setAdvertiserIdList(advertiserIdList);
            if (CollectionUtil.isEmpty(param.getAdvertiserIdList())) {
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "指定账户时，不可输入为空");
            }
            List<Long> effectiveIds = advertiserAcctInfoMapper.queryListByAdvertiserIdAndCorporateId(advertiserIdList,corporateId).stream().map(AdvertiserAcctInfo::getAdvertiserId).distinct().collect(Collectors.toList());
            if (advertiserIdList.size() - effectiveIds.size() != 0) {
                advertiserIdList.removeAll(effectiveIds);
                String idStr = advertiserIdList.stream().map(String::valueOf).collect(Collectors.joining(","));
                throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(), "账户id(" + idStr + ")未录入系统");
            }
        }

        return Result.success(historyRebateInfoExportService.executeExport(param, ExportTypeEnum.HISTORY_REBATE_INFO_LIST, userId, ExportHistoryRebateInfoRecordVo.class, ExportSourceTypeEnum.OCEAN));
    }
}
