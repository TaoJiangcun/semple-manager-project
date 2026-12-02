package com.semple.manager.base.service.ocean.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.semple.manager.base.bean.ocean.AdvertiserAcctRebateInfo;
import com.semple.manager.base.bean.ocean.DistributionMode;
import com.semple.manager.base.bean.ocean.OceanIndustryInfo;
import com.semple.manager.base.bean.ocean.RebateInfo;
import com.semple.manager.base.domain.PageRequest;
import com.semple.manager.base.exception.BaseServiceException;
import com.semple.manager.base.mapper.ocean.*;
import com.semple.manager.base.service.ocean.AdvertiserAcctRebateInfoService;
import com.semple.manager.base.service.ocean.IndustryClassRuleInfoService;
import com.semple.manager.base.service.ocean.RebateInfoService;
import com.semple.manager.base.utils.PageUtil;
import com.semple.manager.base.vo.enums.ExceptionEnum;
import com.semple.manager.base.vo.req.*;
import com.semple.manager.base.vo.resp.*;
import com.semple.manager.utils.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * packageName com.semple.manager.base.service.ocean.impl
 *
 * @author feilong
 * @version JDK 8
 * @className RebateInfoServiceImpl
 * @date 2024/7/2
 * @description 返点管理
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RebateInfoServiceImpl extends ServiceImpl<RebateInfoMapper, RebateInfo> implements RebateInfoService {

    private final RebateInfoMapper rebateInfoMapper;

    private final AdvertiserAcctInfoMapper advertiserAcctInfoMapper;

    private final IndustryClassRuleInfoService industryClassRuleInfoService;

    private final AdvertiserAcctRebateInfoService advertiserAcctRebateInfoService;

    private final AdvertiserAcctRebateInfoMapper advertiserAcctRebateInfoMapper;

    private final OceanIndustryInfoMapper oceanIndustryInfoMapper;

    private final DistributionModeMapper distributionModeMapper;

    @Override
    public RebateInfo insert(AddRebateInfoReqVo rebateInfo) {
        RebateInfo rebateInfo1 = new RebateInfo();
        BeanUtils.copyProperties(rebateInfo, rebateInfo1);
        rebateInfo1.setCreateBy(rebateInfo.getCreatedBy());
        rebateInfo1.setUpdateBy(rebateInfo.getCreatedBy());
        // 判断当前返点是否存在
        LambdaQueryWrapper<RebateInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RebateInfo::getCustId, rebateInfo.getCustId())
                .eq(RebateInfo::getAgentId, rebateInfo.getAgentId())
                .eq(RebateInfo::getAcctTypeId, rebateInfo.getAcctTypeId())
                .eq(RebateInfo::getAcctTypeRuleId, rebateInfo.getAcctTypeRuleId())
                .eq(RebateInfo::getIndustryTypeId, rebateInfo.getIndustryTypeId())
                .eq(RebateInfo::getSystemTagId, rebateInfo.getSystemTagId())
                .eq(RebateInfo::getDeleted, 1)
                .in(RebateInfo::getEffectiveStatusCode,"PENDING_EFFECTIVE", "IN_EFFECTIVE");
        if (rebateInfoMapper.selectCount(queryWrapper) > 0) {
            throw new BaseServiceException(ExceptionEnum.RECORD_FOUNT.getCode(), "当前返点信息已存在，请更新！");
        }
        rebateInfo1.setEffectiveStatusCode(rebateInfo.getEffectiveStatusCode());
        if (rebateInfoMapper.insert(rebateInfo1) != 1) {
            throw new BaseServiceException(ExceptionEnum.INSERT_ERROR);
        }
        // 当返点为生效时，找到符合条件的广告账户，结束当前生效的返点，并新增返点
        if(rebateInfo1.getEffectiveStatusCode().equals("IN_EFFECTIVE")){
            this.updateAdvertiserAcctRebateInfo(null,rebateInfo1);
        }
        return rebateInfoMapper.selectById(rebateInfo1.getId());
    }

    @Override
    public Boolean delete(Long id, String userId) {
        RebateInfo rebateInfo = rebateInfoMapper.selectById(id);
        if (rebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        // 已失效的返点不可删除
        if (rebateInfo.getEffectiveStatusCode().equals("EXPIRED_EFFECTIVE")) {
            throw new BaseServiceException(ExceptionEnum.REBATE_EFFECTIVE_STATUS_NOT_DELETE);
        }
        LambdaUpdateWrapper<RebateInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(RebateInfo::getId, id)
                .set(RebateInfo::getDeleted, 0)
                .set(RebateInfo::getUpdateBy, userId);
        // 修改没有失效的广告账户返点信息为失效
        LambdaUpdateWrapper<AdvertiserAcctRebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        rebateInfoLambdaUpdateWrapper.eq(AdvertiserAcctRebateInfo::getRebateId, rebateInfo.getId())
                .eq(AdvertiserAcctRebateInfo::getDeleted, 1)
                .isNull(AdvertiserAcctRebateInfo::getEndTime)
                .set(AdvertiserAcctRebateInfo::getEndTime, new Date());
        advertiserAcctRebateInfoService.update(rebateInfoLambdaUpdateWrapper);
        return rebateInfoMapper.update(updateWrapper) == 1;
    }

    @Override
    public Long update(UpdateRebateInfoReqVo updateRebateInfoReqVo) {
        if (updateRebateInfoReqVo.getEffectiveStatusCode().equals("IN_EFFECTIVE")) {
            // 修改当前生效的返点为失效
            RebateInfo oldRebateInfo = new RebateInfo();
            oldRebateInfo.setCustId(updateRebateInfoReqVo.getCustId());
            oldRebateInfo.setAgentId(updateRebateInfoReqVo.getAgentId());
            oldRebateInfo.setAcctTypeId(updateRebateInfoReqVo.getAcctTypeId());
            oldRebateInfo.setAcctTypeRuleId(updateRebateInfoReqVo.getAcctTypeRuleId());
            oldRebateInfo.setIndustryTypeId(updateRebateInfoReqVo.getIndustryTypeId());
            oldRebateInfo.setSystemTagId(updateRebateInfoReqVo.getSystemTagId());
            oldRebateInfo.setUpdateBy(updateRebateInfoReqVo.getUpdateBy());
            this.updateAdvertiserAcctRebateInfo(oldRebateInfo, null);
        } else if (updateRebateInfoReqVo.getEffectiveStatusCode().equals("PENDING_EFFECTIVE")) {
            // 修改当前待生效的返点为失效
            LambdaUpdateWrapper<RebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            rebateInfoLambdaUpdateWrapper.eq(RebateInfo::getEffectiveStatusCode, "PENDING_EFFECTIVE")
                    .eq(RebateInfo::getCustId, updateRebateInfoReqVo.getCustId())
                    .eq(RebateInfo::getAgentId, updateRebateInfoReqVo.getAgentId())
                    .eq(RebateInfo::getAcctTypeId, updateRebateInfoReqVo.getAcctTypeId())
                    .eq(RebateInfo::getAcctTypeRuleId, updateRebateInfoReqVo.getAcctTypeRuleId())
                    .eq(RebateInfo::getIndustryTypeId, updateRebateInfoReqVo.getIndustryTypeId())
                    .eq(RebateInfo::getSystemTagId, updateRebateInfoReqVo.getSystemTagId())
                    .set(RebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                    .set(RebateInfo::getUpdateBy, updateRebateInfoReqVo.getUpdateBy())
                    .set(RebateInfo::getEndTime, new Date());
            rebateInfoMapper.update(null, rebateInfoLambdaUpdateWrapper);
        }
        // 新增返点
        RebateInfo rebateInfo = new RebateInfo();
        rebateInfo.setAcctTypeId(updateRebateInfoReqVo.getAcctTypeId());
        rebateInfo.setAcctTypeRuleId(updateRebateInfoReqVo.getAcctTypeRuleId());
        rebateInfo.setAgentId(updateRebateInfoReqVo.getAgentId());
        rebateInfo.setCustId(updateRebateInfoReqVo.getCustId());
        rebateInfo.setIndustryTypeId(updateRebateInfoReqVo.getIndustryTypeId());
        rebateInfo.setSystemTagId(updateRebateInfoReqVo.getSystemTagId());
        rebateInfo.setRebateTypeId(updateRebateInfoReqVo.getRebateTypeId());
        rebateInfo.setPrivatePolicy(updateRebateInfoReqVo.getPrivatePolicy());
        rebateInfo.setPublicPolicy(updateRebateInfoReqVo.getPublicPolicy());
        rebateInfo.setPrivateAfter(updateRebateInfoReqVo.getPrivateAfter());
        rebateInfo.setPublicAfter(updateRebateInfoReqVo.getPublicAfter());
        rebateInfo.setEffectiveTime(updateRebateInfoReqVo.getEffectiveTime());
        rebateInfo.setEffectiveStatusCode(updateRebateInfoReqVo.getEffectiveStatusCode());
        rebateInfo.setCreateBy(updateRebateInfoReqVo.getUpdateBy());
        rebateInfo.setUpdateBy(updateRebateInfoReqVo.getUpdateBy());
        rebateInfoMapper.insert(rebateInfo);
        if (rebateInfo.getEffectiveStatusCode().equals("IN_EFFECTIVE")){
            this.updateAdvertiserAcctRebateInfo(null, rebateInfo);
        }
        return rebateInfo.getId();
    }

    private void updateAdvertiserAcctRebateInfo(RebateInfo oldRebateInfo, RebateInfo newRebateInfo) {
        if (oldRebateInfo != null) {
            // 修改当前生效的返点为失效
            LambdaQueryWrapper<RebateInfo> rebateInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
            rebateInfoLambdaQueryWrapper.select(RebateInfo::getId)
                    .eq(RebateInfo::getEffectiveStatusCode, "IN_EFFECTIVE")
                    .eq(RebateInfo::getCustId, oldRebateInfo.getCustId())
                    .eq(RebateInfo::getAgentId, oldRebateInfo.getAgentId())
                    .eq(RebateInfo::getAcctTypeId, oldRebateInfo.getAcctTypeId())
                    .eq(RebateInfo::getAcctTypeRuleId, oldRebateInfo.getAcctTypeRuleId())
                    .eq(RebateInfo::getIndustryTypeId, oldRebateInfo.getIndustryTypeId())
                    .eq(RebateInfo::getSystemTagId, oldRebateInfo.getSystemTagId());
            if (newRebateInfo != null){
                rebateInfoLambdaQueryWrapper.ne(RebateInfo::getId, newRebateInfo.getId());
            }
            List<Long> ids = rebateInfoMapper.selectObjs(rebateInfoLambdaQueryWrapper);
            if (!CollectionUtils.isEmpty(ids)) {
                rebateInfoMapper.update(null, new LambdaUpdateWrapper<RebateInfo>()
                        .in(RebateInfo::getId, ids)
                        .set(RebateInfo::getEffectiveStatusCode, "EXPIRED_EFFECTIVE")
                        .set(RebateInfo::getUpdateBy, oldRebateInfo.getUpdateBy())
                        .set(RebateInfo::getEndTime, new Date()));
                // 修改没有失效
                LambdaUpdateWrapper<AdvertiserAcctRebateInfo> rebateInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                rebateInfoLambdaUpdateWrapper.in(AdvertiserAcctRebateInfo::getRebateId, ids)
                        .eq(AdvertiserAcctRebateInfo::getDeleted, 1)
                        .isNull(AdvertiserAcctRebateInfo::getEndTime)
                        .set(AdvertiserAcctRebateInfo::getEndTime, new Date());
                advertiserAcctRebateInfoService.update( rebateInfoLambdaUpdateWrapper);
            }
        }
        if (newRebateInfo != null) {
           advertiserAcctRebateInfoService.addAdvertiserAcctRebateInfoByRebateId(newRebateInfo.getId());
        }
    }

    @Override
    public Boolean updateEffectiveStatusById(Long id) {
        RebateInfo rebateInfo = rebateInfoMapper.selectById(id);
        if (rebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        rebateInfo.setUpdateTime(new Date());
        rebateInfo.setEffectiveTime(new Date());
        rebateInfo.setEffectiveStatusCode("IN_EFFECTIVE");
        rebateInfoMapper.updateById(rebateInfo);
        this.updateAdvertiserAcctRebateInfo(rebateInfo, rebateInfo);
        return true;
    }

    @Override
    public List<Long> findDeleteRebateLinkAdvertiser(Long id) {
        RebateInfo rebateInfo = rebateInfoMapper.selectById(id);
        if (rebateInfo == null) {
            throw new BaseServiceException(ExceptionEnum.RECORD_NO_FOUNT.getCode(), "未查询到返点信息");
        }
        return advertiserAcctInfoMapper.findDeleteRebateLinkAdvertiser(rebateInfo.getIndustryTypeId());
    }


    @Override
    public Page<RebateInfoRespVo> findAll(QueryRebateInforReqVo reqVo) {
        if (reqVo.getPageSize()== null){
            reqVo.setPageSize(10);
        }
        if (reqVo.getPageIndex()== null){
            reqVo.setPageIndex(1);
        }
        PageRequest pageRequest = PageUtil.buildPageRequest(reqVo.getPageIndex(), reqVo.getPageSize());
        QueryWrapper<RebateInfo> queraWrapper = new QueryWrapper<>();
        queraWrapper.eq("agent_info.corporate_id", reqVo.getCorporateId());
        if (reqVo.getCustId() != null && reqVo.getCustId() > 0L) {
            queraWrapper.eq("t.cust_id", reqVo.getCustId());
        }
        if (reqVo.getAgentId() != null && reqVo.getAgentId() > 0L) {
            queraWrapper.eq("t.agent_id", reqVo.getAgentId());
        }
        if (reqVo.getAcctTypeId() != null && reqVo.getAcctTypeId() > 0L) {
            queraWrapper.eq("t.acct_type_id", reqVo.getAcctTypeId());
        }
        if (reqVo.getAcctTypeRuleId() != null && reqVo.getAcctTypeRuleId() > 0L){
            queraWrapper.eq("t.acct_type_rule_id", reqVo.getAcctTypeRuleId());
        }
        if (reqVo.getIndustryClassId() != null && reqVo.getIndustryClassId() > 0L) {
            queraWrapper.eq("t.industry_type_id", reqVo.getIndustryClassId());
        }
        if (reqVo.getSystemTagId() != null && reqVo.getSystemTagId() > 0L) {
            queraWrapper.eq("t.system_tag_id", reqVo.getSystemTagId());
        }
        if (StringUtils.hasLength(reqVo.getEffectiveStatus())) {
            queraWrapper.eq("t.effective_status_code", reqVo.getEffectiveStatus());
        }
        // 增加返点id搜索
        if(!StringUtils.isEmpty(reqVo.getRePointId())){
            queraWrapper.eq("t.id", reqVo.getRePointId());
        }

        return (Page<RebateInfoRespVo>) rebateInfoMapper.findRebateInfoPage(new Page<>(pageRequest.getPageIndex(), pageRequest.getPageSize()), queraWrapper);
    }

    @Override
    public List<QueryRebateEffectiveStatusCountRespVo> findGroupByEffectiveStatusCount(Long corporateId,Long custId,String rePointId) {
        QueryWrapper<RebateInfo> queraWrapper = new QueryWrapper<>();
        queraWrapper.eq("agent_info.corporate_id", corporateId);
        if (custId != null && custId > 0L) {
            queraWrapper.eq("t.cust_id", custId);
        }
        if(!StringUtils.isEmpty(rePointId)){
            queraWrapper.eq("t.id", rePointId);
        }
        return rebateInfoMapper.findGroupByEffectiveStatusCount(queraWrapper);
    }

    @Override
    public List<RebateInfoRespVo> findUpdateRebate(Long corporateId, Long agentId, Long acctTypeId,Long acctTypeRuleId, Long industryClassId, Long systemTagId, BigDecimal publicPolicy, String publicPolicyWhere,
                                                   BigDecimal privatePolicy, String privatePolicyWhere,String id, String custId) {
        QueryWrapper<RebateInfo> queraWrapper = new QueryWrapper<>();
        queraWrapper.eq("t.deleted", 1).eq("agent_info.corporate_id", corporateId);
        if (agentId != null) {
            queraWrapper.eq("t.agent_id", agentId);
        }
        if (acctTypeId != null && acctTypeId > 0L) {
            queraWrapper.eq("t.acct_type_id", acctTypeId);
        }
        if (acctTypeRuleId != null && acctTypeRuleId > 0L){
            queraWrapper.eq("t.acct_type_rule_id", acctTypeRuleId);
        }
        if (industryClassId != null && industryClassId > 0L) {
            queraWrapper.eq("t.industry_type_id", industryClassId);
        }
        if (systemTagId != null && systemTagId > 0L) {
            queraWrapper.eq("t.system_tag_id", systemTagId);
        }
        if (!StringUtils.isEmpty(id)) {
            queraWrapper.eq("t.id", id);
        }
        if (!StringUtils.isEmpty(custId)) {
            queraWrapper.eq("t.cust_id", custId);
        }
        if (publicPolicy != null) {
            queraWrapper.apply("public_policy" + publicPolicyWhere + publicPolicy);
        }
        if (privatePolicy != null) {
            queraWrapper.apply("private_after" + privatePolicyWhere + privatePolicy);
        }
        return rebateInfoMapper.getUpdateRebate(queraWrapper);
    }

    @Override
    public List<RebateInfoRespVo> findList(Wrapper<RebateInfo> wrapper) {
        QueryWrapper<RebateInfo> queryWrapper = (QueryWrapper<RebateInfo>) wrapper;
        queryWrapper.eq("t.deleted",1);
        return rebateInfoMapper.findList(queryWrapper);
    }

    @Override
    public Map<String,GetRebateInfoRespVo> queryRebateInfo(List<QueryRebateInfoReqVo> queryRebateInfoList) {
        Map<String,GetRebateInfoRespVo> rebateInfoMap = new HashMap<>();
        for (QueryRebateInfoReqVo queryRebateInfoReqVo : queryRebateInfoList) {
            List<QueryIndustryClassRuleInfoListRespVo> industryClassList = industryClassRuleInfoService.findList(queryRebateInfoReqVo.getAcctTypeId(), queryRebateInfoReqVo.getFirstIndustryId(), queryRebateInfoReqVo.getSecondIndustryId(), queryRebateInfoReqVo.getDistributionModeId());
            String industryTypeName = null;
            Long industryTypeId = null;
            if (!CollectionUtils.isEmpty(industryClassList)) {
                if (industryClassList.get(0) != null) {
                    queryRebateInfoReqVo.setIndustryTypeId(industryClassList.get(0).getIndustryClassId());
                    industryTypeName = industryClassList.get(0).getIndustryClassName();
                    industryTypeId = industryClassList.get(0).getIndustryClassId();
                } else {
                    log.info("未查到到行业分类，参数:{}", JsonUtils.toJson(queryRebateInfoReqVo));
                }
            }
            GetRebateInfoRespVo getRebateInfoRespVo = rebateInfoMapper.queryRebateInfo(queryRebateInfoReqVo);
            if(getRebateInfoRespVo!=null) {
                getRebateInfoRespVo.setIndustryTypeName(industryTypeName);
                getRebateInfoRespVo.setIndustryTypeId(industryTypeId);
            }
            rebateInfoMap.put(String.valueOf(queryRebateInfoReqVo.getAdvertiserId()), getRebateInfoRespVo);
        }
        return rebateInfoMap;
    }

    @Override
    public Page<QueryHistoryRebateInfoRespVo> queryHistoryRebateInfo(QueryHistoryRebateInfoExportReqVo param) {
        param.setQueryType(param.getQueryType() != null ? param.getQueryType() : 1);
        param.setStartTime(org.apache.commons.lang3.StringUtils.isNotBlank(param.getStartTime()) ? param.getStartTime() + " 00:00:00" : null);
        param.setEndTime(org.apache.commons.lang3.StringUtils.isNotBlank(param.getEndTime()) ? param.getEndTime() + " 23:59:59" : null);

        if (param.getQueryType() == 1 && param.getAdvertiserId() == null) {
            throw new BaseServiceException(ExceptionEnum.PARAM_ERROR.getCode(),"广告账户id必填");
        }

        Page<QueryHistoryRebateInfoRespVo> page = advertiserAcctRebateInfoMapper.queryHistoryRebateInfo(new Page<>(param.getPageIndex(), param.getPageSize()), param);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return page;
        }

        //分类ID
        List<Long> industryIds = page.getRecords().stream()
                .flatMap(respVo -> Stream.of(respVo.getFirstIndustryId(), respVo.getSecondIndustryId()))
                .distinct().collect(Collectors.toList());
        Map<Long, String> industryInfoMap = CollectionUtil.isNotEmpty(industryIds) ? oceanIndustryInfoMapper.selectBatchIds(industryIds).stream().collect(Collectors.toMap(OceanIndustryInfo::getId, OceanIndustryInfo::getIndustryName)) : Collections.EMPTY_MAP;

        //投放形式id
        List<Long> distributionModeIds = page.getRecords().stream().map(QueryHistoryRebateInfoRespVo::getDistributionModeId).distinct().collect(Collectors.toList());
        Map<Long, String> distributionModeMap = CollectionUtil.isNotEmpty(distributionModeIds) ? distributionModeMapper.selectBatchIds(distributionModeIds).stream().collect(Collectors.toMap(DistributionMode::getId, DistributionMode::getDistributionModeName)) : Collections.EMPTY_MAP;

        page.getRecords().forEach(x -> {
            x.setFirstIndustryName(industryInfoMap.get(x.getFirstIndustryId()));
            x.setSecondIndustryName(industryInfoMap.get(x.getSecondIndustryId()));
            x.setDistributionModeName(distributionModeMap.get(x.getDistributionModeId()));
        });

        return page;
    }

    @Override
    public RebateInfo getRebateInfoByAdvertiserInfo(Long agentId, Long custId, Long advertiserId, Long acctTypeId, Long acctTypeRuleId, Long industryClassId, Long systemTagId, Integer effectiveStatus) {
        String effectiveStatusCode = "";
        if(effectiveStatus == 1){
            effectiveStatusCode = "IN_EFFECTIVE";
        } else if (effectiveStatus == 2){
            effectiveStatusCode = "PENDING_EFFECTIVE";
        }else if (effectiveStatus == 3){
            effectiveStatusCode = "EXPIRED_EFFECTIVE";
        }
        return baseMapper.getRebateInfoByAdvertiserInfo(agentId, custId, advertiserId, acctTypeId, acctTypeRuleId, industryClassId, systemTagId, effectiveStatusCode);
    }
}
